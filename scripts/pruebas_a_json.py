"""Corre las pruebas JVM de la app N veces y produce `resultados.json` + `visor.html`.

Todo sale de los reportes JUnit ORIGINALES de Gradle (TEST-*.xml); no se escribe ningún número a mano.

Uso (desde la raíz del repo frontend):
    python scripts/pruebas_a_json.py --ejecutar 5            # corre Gradle 5 veces y genera todo
    python scripts/pruebas_a_json.py --desde RUTA/corridas   # reutiliza run-1..run-N ya guardados
                                                             # (carpeta que deja scripts/correr_pruebas_app.sh)
    -o DIR   carpeta de salida (por defecto pruebas/resultados/<fecha>_<commit>)

Salida:
    run-k/corrida.json  lo escribe Gradle (app/build.gradle.kts) cada vez que corren las pruebas
    resultados.json  corridas + pruebas consolidadas (estado y tiempo por corrida, inestables)
    visor.html       interfaz autocontenida (se abre con doble clic, sin servidor) con las pruebas ejecutadas
    run-k/TEST-*.xml copia de los reportes originales de cada corrida (con --ejecutar)
"""

import argparse
import csv
import json
import os
import shutil
import statistics
import subprocess
import sys
import xml.etree.ElementTree as ET
from datetime import datetime
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
RESULTS = REPO / "app" / "build" / "test-results" / "testDebugUnitTest"
GRADLEW = str(REPO / ("gradlew.bat" if os.name == "nt" else "gradlew"))
JAVA_HOME = os.environ.get("JAVA_HOME") or r"C:\Program Files\Android\Android Studio\jbr"
COMANDO = [GRADLEW, ":app:testDebugUnitTest", "--rerun", "--console=plain"]
VALIDACION = REPO / "app" / "build" / "validacion"  # lo escribe tests/unit/PoligonosValidacionTest.kt
JSON_GRADLE = REPO / "app" / "build" / "pruebas-json" / "corrida.json"  # lo escribe app/build.gradle.kts
PREFIJO = "EVIDENCIA_JSON "
NL = chr(10)
# Grupos de pruebas (equivalen a -g unitarias|integracion de scripts/correr_pruebas.sh del backend)
# Los 7 tipos de prueba del proyecto, por prefijo del ID (@Evidencia). No hay ningún otro tipo.
TIPOS = {"FU": "Unitaria", "FI": "Integración", "FF": "Funcional", "FH": "Humo", "FL": "Carga", "FC": "Caja negra", "FB": "Caja blanca"}
ORDEN_TIPOS = ["Humo", "Unitaria", "Caja blanca", "Caja negra", "Integración", "Funcional", "Carga"]


def tipo_de(id_: str, clase: str) -> str:
    """Tipo por prefijo del ID; sin ID: lógica de la app = Unitaria; las capturas de diseño no son un tipo de prueba."""
    if id_[:2] in TIPOS:
        return TIPOS[id_[:2]]
    return "Sin clasificar" if "DesignScreenshots" in clase else "Unitaria"


GRUPOS = {
    "todas": [],
    "unitarias": ["com.metrik.app.core.*", "com.metrik.app.gps.*", "com.metrik.app.sensors.*",
                  "com.metrik.app.feature.*", "com.metrik.app.screenshots.*", "com.metrik.app.ui.*"],
    "integracion": ["com.metrik.app.data.*"],
    "funcionales": ["com.metrik.app.functional.*"],
    "humo": ["com.metrik.app.smoke.*"],
    "carga": ["com.metrik.app.load.*"],
    "caja-blanca": ["com.metrik.app.whitebox.*"],
}


def git(*args: str) -> str:
    try:
        return subprocess.run(["git", *args], cwd=REPO, capture_output=True, text=True, encoding="utf-8").stdout.strip()
    except OSError:
        return ""


def estado_de(caso: ET.Element) -> str:
    if caso.find("failure") is not None:
        return "fallida"
    if caso.find("error") is not None:
        return "error"
    if caso.find("skipped") is not None:
        return "omitida"
    return "aprobada"


def leer_metadatos(carpeta: Path) -> dict:
    """@Evidencia de cada prueba (líneas EVIDENCIA_JSON en la salida estándar del XML de su clase)."""
    meta = {}
    for f in sorted(carpeta.glob("TEST-*.xml")):
        for linea in (ET.parse(f).getroot().findtext("system-out") or "").splitlines():
            linea = linea.strip()
            if linea.startswith(PREFIJO):
                try:
                    d = json.loads(linea[len(PREFIJO):])
                    meta[(d.get("clase"), d.get("metodo"))] = d
                except json.JSONDecodeError:
                    pass
    return meta


def leer_corrida(carpeta: Path) -> dict:
    """Una corrida = el corrida.json que Gradle escribe al terminar las pruebas (+ metadatos del XML)."""
    archivo = carpeta / "corrida.json"
    if not archivo.exists():
        raise SystemExit(f"{carpeta}: falta corrida.json (¿las pruebas no terminaron? mira gradle.log)")
    bruto = json.loads(archivo.read_text(encoding="utf-8"))
    meta = leer_metadatos(carpeta)
    pruebas = []
    for t in bruto["pruebas"]:
        m = t.get("meta") or meta.get((t["clase"], t["metodo"]), {})
        pruebas.append({
            "clave": f"{t['clase']}::{t['metodo']}", "clase": t["clase"], "metodo": t["metodo"],
            "id": m.get("id", ""), "nombre": m.get("nombre", ""), "requisito": m.get("requisito", ""),
            "objetivo": m.get("objetivo", ""), "entrada": m.get("entrada", ""), "esperado": m.get("esperado", ""),
            "obtenido": m.get("obtenido", ""), "estado": t["estado"], "tiempo_s": t["tiempo_ms"] / 1000,
            "mensaje_fallo": t.get("mensaje_fallo", ""), "log": t.get("log", ""),
        })
    return {
        "total": bruto["total"], "aprobadas": bruto["aprobadas"], "fallidas": bruto["fallidas"],
        "omitidas": bruto["omitidas"], "tiempo_s": round((bruto["fin_ms"] - bruto["inicio_ms"]) / 1000, 3),
        "pruebas": pruebas,
    }


def consolidar(corridas: list[dict]) -> list[dict]:
    """Una fila por prueba con su estado y tiempo en cada corrida; marca las inestables."""
    claves: dict[str, list] = {}
    for k, run in enumerate(corridas):
        for p in run["pruebas"]:
            claves.setdefault(p["clave"], [None] * len(corridas))[k] = p
    filas = []
    for clave, por_corrida in claves.items():
        presentes = [p for p in por_corrida if p]
        base = presentes[0]
        estados = [p["estado"] if p else "ausente" for p in por_corrida]
        tiempos = [p["tiempo_s"] for p in presentes]
        filas.append({
            "clave": clave, "clase": base["clase"], "metodo": base["metodo"], "id": base["id"],
            "tipo": tipo_de(base["id"], base["clase"]),
            "nombre": base["nombre"], "requisito": base["requisito"], "objetivo": base["objetivo"],
            "entrada": base["entrada"], "esperado": base["esperado"],
            "obtenido": [p["obtenido"] if p else "" for p in por_corrida],
            "estados": estados,
            "tiempos_s": [p["tiempo_s"] if p else None for p in por_corrida],
            "tiempo_medio_s": round(statistics.mean(tiempos), 4),
            "tiempo_de_s": round(statistics.stdev(tiempos), 4) if len(tiempos) > 1 else 0.0,
            "mensaje_fallo": next((p["mensaje_fallo"] for p in presentes if p["mensaje_fallo"]), ""),
            "logs": [p["log"] if p else "" for p in por_corrida],
            "estable": len(set(estados)) == 1,
        })
    return sorted(filas, key=lambda f: (f["id"] == "", f["id"], f["clave"]))


def ejecutar(n: int, destino: Path, grupo: str) -> list[Path]:
    env = {**os.environ, "JAVA_HOME": JAVA_HOME}
    carpetas = []
    for k in range(1, n + 1):
        print(f"== Corrida {k} de {n} ==", flush=True)
        shutil.rmtree(RESULTS, ignore_errors=True)
        JSON_GRADLE.unlink(missing_ok=True)
        shutil.rmtree(VALIDACION, ignore_errors=True)
        carpeta = destino / f"run-{k}"
        carpeta.mkdir(parents=True, exist_ok=True)
        with open(carpeta / "gradle.log", "w", encoding="utf-8") as log:
            filtro = [x for patron in GRUPOS[grupo] for x in ("--tests", patron)]
            code = subprocess.run([*COMANDO, *filtro], cwd=REPO, env=env, stdout=log, stderr=subprocess.STDOUT).returncode
        for x in RESULTS.glob("TEST-*.xml"):
            shutil.copy(x, carpeta)
        shutil.copy(JSON_GRADLE, carpeta / "corrida.json")
        if VALIDACION.exists():
            shutil.copytree(VALIDACION, carpeta / "validacion", dirs_exist_ok=True)
        print(f"   código de salida {code}", flush=True)
        carpetas.append(carpeta)
    return carpetas


def por_tipo(pruebas: list[dict]) -> list[dict]:
    """Una fila por tipo de prueba: cuántas pruebas hay y cuántas fallan en alguna corrida."""
    filas = []
    for t in [*ORDEN_TIPOS, "Sin clasificar"]:
        ps = [p for p in pruebas if p["tipo"] == t]
        if ps:
            filas.append({"tipo": t, "pruebas": len(ps),
                          "con_fallas": sum(1 for p in ps if any(e in ("fallida", "error") for e in p["estados"])),
                          "inestables": sum(1 for p in ps if not p["estable"])})
    return filas


def escribir_resumen(destino: Path, d: dict) -> None:
    """resumen.md y resumen.csv, calculados desde los mismos datos (nada copiado a mano)."""
    m, r = d["meta"], d["resumen"]
    md = [f"# Resumen de {m['corridas']} corridas: {m['proyecto']}", "",
          f"- Commit: `{m['commit']}` (rama `{m['rama']}`) · generado {m['generado']}",
          f"- Comando: `{m['comando']}`", f"- Pruebas distintas: {r['pruebas_distintas']}",
          f"- Corridas sin fallas: {r['corridas_sin_fallas']} de {m['corridas']}",
          f"- Tiempo total por corrida: {r['tiempo_medio_s']} ± {r['tiempo_de_s']} s (media ± DE)", "",
          "| Corrida | Total | Aprobadas | Fallidas | Omitidas | Tiempo (s) |", "|---|---|---|---|---|---|"]
    md += [f"| {c['corrida']} | {c['total']} | {c['aprobadas']} | {c['fallidas']} | {c['omitidas']} | {c['tiempo_s']} |"
           for c in d["corridas"]]
    md += ["", "## Por tipo de prueba", "", "| Tipo | Pruebas | Con fallas | Inestables |", "|---|---|---|---|"]
    md += [f"| {t['tipo']} | {t['pruebas']} | {t['con_fallas']} | {t['inestables']} |" for t in d["por_tipo"]]
    md += ["", f"## Pruebas con fallas ({len(r['pruebas_con_fallas'])})", ""]
    md += [f"- `{x}`" for x in r["pruebas_con_fallas"]] or ["Ninguna."]
    md += ["", f"## Pruebas inestables: distinto resultado entre corridas ({len(r['pruebas_inestables'])})", ""]
    md += [f"- `{x}`" for x in r["pruebas_inestables"]] or ["Ninguna."]
    (destino / "resumen.md").write_text("\n".join(md) + "\n", encoding="utf-8")
    cols = ["id", "tipo", "clase", "metodo", *[f"estado_corrida_{k}" for k in range(1, m["corridas"] + 1)], "tiempo_medio_s", "tiempo_de_s", "estable"]
    with open(destino / "resumen.csv", "w", encoding="utf-8", newline="") as f:
        w = csv.writer(f)
        w.writerow(cols)
        for p in d["pruebas"]:
            w.writerow([p["id"], p["tipo"], p["clase"], p["metodo"], *p["estados"], p["tiempo_medio_s"], p["tiempo_de_s"], p["estable"]])


def fuente_de(clase: str) -> str:
    """Ruta (relativa al repo) del código de la prueba."""
    nombre = clase.split(".")[-1].split("$")[0]
    for raiz in (REPO / "app" / "src", REPO / "tests"):
        for f in raiz.rglob(f"{nombre}.kt"):
            return f.relative_to(REPO).as_posix()
    return "(no encontrado)"


def validacion_poligonos(carpetas: list[Path]) -> list[dict]:
    """Errores contra valores exactos por figura (de la corrida 1) y si todas las corridas dieron lo mismo."""
    res = []
    base = carpetas[0] / "validacion"
    for f in sorted(base.glob("*.json")) if base.exists() else []:
        d = json.loads(f.read_text(encoding="utf-8"))
        iguales = all((c / "validacion" / f.name).exists() and
                      json.loads((c / "validacion" / f.name).read_text(encoding="utf-8")) == d for c in carpetas[1:])
        d["clave"] = f.stem
        d["identico_entre_corridas"] = iguales
        res.append(d)
    return res


def escribir_readmes(destino: Path, d: dict) -> None:
    """Un README.md por prueba: escenario, datos técnicos, salidas, código y resultado (todo desde los datos reales)."""
    m = d["meta"]
    carpeta = destino / "pruebas"
    carpeta.mkdir(exist_ok=True)
    indice = ["# Pruebas ejecutadas", "", f"Commit `{m['commit']}` · {m['corridas']} corridas · generado {m['generado']}", "",
              "| Prueba | Tipo | Resultado por corrida | Tiempo medio (s) |", "|---|---|---|---|"]
    for p in d["pruebas"]:
        nombre = p["id"] or f"{p['clase'].split('.')[-1]}_{p['metodo']}"
        res = "".join({"aprobada": "✅", "fallida": "❌", "error": "❌", "omitida": "⏭"}.get(e, "?") for e in p["estados"])
        lineas = [f"# {nombre}: {p['nombre'] or p['metodo']}", "",
                  "## Escenario", "", f"- Tipo de prueba: {p['tipo']}", f"- Requisito: {p['requisito'] or '—'}", f"- Objetivo: {p['objetivo'] or '—'}", "",
                  "## Datos técnicos", "", f"- Entrada: {p['entrada'] or '—'}", f"- Resultado esperado: {p['esperado'] or '—'}",
                  f"- Clase y método: `{p['clase']}::{p['metodo']}`", f"- Código de la prueba: `{fuente_de(p['clase'])}`",
                  f"- Ejecutada con: `{m['comando']}` (commit `{m['commit']}`)", "",
                  "## Salidas (una por corrida)", ""]
        lineas += [f"{k}. `{o or '—'}`" for k, o in enumerate(p["obtenido"], 1)]
        lineas += ["", "## Resultado", "", "| Corrida | Estado | Tiempo (s) |", "|---|---|---|"]
        lineas += [f"| {k} | {e} | {t if t is not None else '—'} |" for k, (e, t) in enumerate(zip(p["estados"], p["tiempos_s"]), 1)]
        lineas += ["", f"Tiempo medio {p['tiempo_medio_s']} ± {p['tiempo_de_s']} s · "
                   + ("mismo resultado en todas las corridas." if p["estable"] else "**el resultado cambió entre corridas.**")]
        for k, lg in enumerate(p["logs"], 1):
            if lg.strip():
                lineas += ["", f"Log de la corrida {k} (salida de la prueba, de Gradle):", "", "```", lg.rstrip(), "```"]
        if p["mensaje_fallo"]:
            lineas += ["", "Mensaje de fallo:", "", "```", p["mensaje_fallo"], "```"]
        if p["id"] and (destino / "run-1" / "evidencias" / f"{p['id']}.png").exists():
            lineas += ["", f"Captura real de pantalla del celular (corrida 1): `run-1/evidencias/{p['id']}.png`",
                       "", f"![{p['id']}](../run-1/evidencias/{p['id']}.png)"]
        lineas += ["", "Logs originales: `run-k/gradle.log`, `run-k/TEST-*.xml` y `run-k/corrida.json` (generados por Gradle)."]
        (carpeta / f"{nombre}.md").write_text(NL.join(lineas) + NL, encoding="utf-8")
        indice.append(f"| [{nombre}]({nombre}.md) {p['nombre'] or p['metodo']} | {p['tipo']} | {res} | {p['tiempo_medio_s']} |")
    (carpeta / "README.md").write_text(NL.join(indice) + NL, encoding="utf-8")


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    g = ap.add_mutually_exclusive_group(required=True)
    g.add_argument("--ejecutar", type=int, metavar="N", help="corre Gradle N veces")
    g.add_argument("--desde", type=Path, help="carpeta con run-1..run-N ya generadas")
    ap.add_argument("-o", "--salida", type=Path)
    ap.add_argument("--comando", help="texto del comando que se muestra en el informe (con --desde)")
    ap.add_argument("--proyecto", default="MetriK (app Android)")
    ap.add_argument("-g", "--grupo", choices=list(GRUPOS), default="todas", help="qué pruebas correr (con --ejecutar)")
    a = ap.parse_args()

    commit = git("rev-parse", "--short", "HEAD") or "sin-git"
    if git("status", "--porcelain", "--untracked-files=no"):
        commit += "-con-cambios"
    inicio = datetime.now()
    if a.ejecutar:
        if a.ejecutar < 1:
            ap.error("--ejecutar debe ser >= 1")
        destino = a.salida or REPO / "pruebas" / "resultados" / f"{inicio:%Y-%m-%d_%H%M%S}_{commit}"
        destino.mkdir(parents=True, exist_ok=True)
        carpetas = ejecutar(a.ejecutar, destino, a.grupo)
    else:
        destino = a.salida or a.desde
        destino.mkdir(parents=True, exist_ok=True)
        carpetas = sorted((p for p in a.desde.glob("run-*") if p.is_dir()), key=lambda p: int(p.name.split("-")[1]))
        if not carpetas:
            ap.error(f"{a.desde}: no hay carpetas run-*")

    corridas = []
    for k, c in enumerate(carpetas, 1):
        r = leer_corrida(c)
        r["corrida"] = k
        corridas.append(r)
    pruebas = consolidar(corridas)
    tiempos = [r["tiempo_s"] for r in corridas]
    datos = {
        "meta": {
            "proyecto": a.proyecto, "generado": inicio.isoformat(timespec="seconds"),
            "commit": commit, "rama": git("rev-parse", "--abbrev-ref", "HEAD"),
            "comando": a.comando or (" ".join(["./gradlew", *COMANDO[1:]]) + (f" (grupo: {a.grupo})" if a.ejecutar else "")), "corridas": len(corridas),
            "fuente": "corrida.json escrito por Gradle al correr las pruebas + reportes JUnit XML (TEST-*.xml)",
        },
        "resumen": {
            "pruebas_distintas": len(pruebas),
            "corridas_sin_fallas": sum(1 for r in corridas if r["fallidas"] == 0),
            "pruebas_inestables": [p["clave"] for p in pruebas if not p["estable"]],
            "pruebas_con_fallas": [p["clave"] for p in pruebas if any(e in ("fallida", "error") for e in p["estados"])],
            "tiempo_medio_s": round(statistics.mean(tiempos), 3),
            "tiempo_de_s": round(statistics.stdev(tiempos), 3) if len(tiempos) > 1 else 0.0,
        },
        "por_tipo": por_tipo(pruebas),
        "corridas": [{k: v for k, v in r.items() if k != "pruebas"} for r in corridas],
        "validacion_poligonos": validacion_poligonos(carpetas),
        "pruebas": pruebas,
    }
    (destino / "resultados.json").write_text(json.dumps(datos, ensure_ascii=False, indent=2), encoding="utf-8")
    escribir_resumen(destino, datos)
    escribir_readmes(destino, datos)
    plantilla = (Path(__file__).with_name("visor_plantilla.html")).read_text(encoding="utf-8")
    incrustado = json.dumps(datos, ensure_ascii=False).replace("</", "<\\/")
    (destino / "visor.html").write_text(plantilla.replace("/*DATOS*/null", incrustado), encoding="utf-8")

    r = datos["resumen"]
    print(f"\n{len(corridas)} corridas · {r['pruebas_distintas']} pruebas · "
          f"{len(r['pruebas_con_fallas'])} con fallas · {len(r['pruebas_inestables'])} inestables")
    print(f"Salida: {destino}")
    return 1 if r["pruebas_con_fallas"] else 0


if __name__ == "__main__":
    sys.exit(main())
