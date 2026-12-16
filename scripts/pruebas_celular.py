"""Corre las pruebas del celular (caja negra FC, funcionales FF, humo FH, integración Room FI) N veces y deja
el mismo formato de evidencias que las pruebas JVM: run-k/corrida.json + logs + capturas, y al final
resultados.json, resumen.md/csv, README por prueba y visor.html (los arma scripts/pruebas_a_json.py --desde).

Uso (desde frontend/, con el celular conectado por USB y la depuración USB activada):
    python scripts/pruebas_celular.py -n 5
    python scripts/pruebas_celular.py -n 3 --instalar     # compila e instala app y pruebas antes (hace falta internet la 1.ª vez)
    -o DIR   carpeta de salida (por defecto pruebas/resultados/<fecha>_<commit>_celular)

Todo sale de `adb shell am instrument -w -r` (la salida ORIGINAL de la herramienta se guarda en
run-k/instrumentacion.log) y de lo que las pruebas dejan en el celular (JSON y captura de pantalla por prueba).
Las fallas se registran tal cual: no se reintentan ni se esconden.
"""

import argparse
import json
import os
import shutil
import subprocess
import sys
import tempfile
import time
from datetime import datetime
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
SDK = Path(os.environ.get("ANDROID_HOME", Path(os.environ.get("LOCALAPPDATA", "")) / "Android" / "Sdk"))
ADB = str(SDK / "platform-tools" / ("adb.exe" if os.name == "nt" else "adb"))
GRADLEW = str(REPO / ("gradlew.bat" if os.name == "nt" else "gradlew"))
JAVA_HOME = os.environ.get("JAVA_HOME") or r"C:\Program Files\Android\Android Studio\jbr"
PAQUETE = "com.metrik.app"
RUNNER = f"{PAQUETE}.test/androidx.test.runner.AndroidJUnitRunner"
DIR_DISP = f"/sdcard/Android/data/{PAQUETE}/files/evidencias"
ESTADOS = {0: "aprobada", -1: "fallida", -2: "fallida", -3: "omitida", -4: "omitida"}  # códigos de am instrument


def adb(*args: str, **kw) -> subprocess.CompletedProcess:
    return subprocess.run([ADB, *args], capture_output=True, text=True, encoding="utf-8", errors="replace", **kw)


def git(*args: str) -> str:
    return subprocess.run(["git", *args], cwd=REPO, capture_output=True, text=True, encoding="utf-8").stdout.strip()


def dispositivo() -> dict:
    out = adb("devices").stdout
    if not any(l.endswith("\tdevice") for l in out.splitlines()):
        sys.exit("No hay celular conectado y autorizado (adb devices). Activa la depuración USB.")
    g = lambda p: adb("shell", "getprop", p).stdout.strip()  # noqa: E731
    return {"modelo": g("ro.product.model"), "android": g("ro.build.version.release"), "sdk": g("ro.build.version.sdk")}


def despertar() -> None:
    """Pantalla encendida y sin bloqueo: sin esto Compose no encuentra la pantalla de la app."""
    adb("shell", "input", "keyevent", "KEYCODE_WAKEUP")
    adb("shell", "wm", "dismiss-keyguard")


def correr_instrumentacion(carpeta: Path) -> tuple[list[dict], float]:
    """Ejecuta am instrument -r y lee su salida en vivo, con la hora de inicio y fin de cada prueba."""
    adb("shell", "rm", "-rf", DIR_DISP)
    despertar()
    pruebas, actual, clave, valores = [], {}, None, {}
    t_ini: dict[tuple, float] = {}
    t0 = time.time()
    with open(carpeta / "instrumentacion.log", "w", encoding="utf-8") as log:
        p = subprocess.Popen([ADB, "shell", "am", "instrument", "-w", "-r", RUNNER], stdout=subprocess.PIPE,
                             stderr=subprocess.STDOUT, text=True, encoding="utf-8", errors="replace")
        for linea in p.stdout:
            log.write(linea)
            s = linea.rstrip("\r\n")
            if s.startswith("INSTRUMENTATION_STATUS_CODE:"):
                codigo = int(s.split(":")[1])
                k = (valores.get("class", ""), valores.get("test", ""))
                if codigo == 1:
                    t_ini[k] = time.time()
                elif k[1]:
                    pruebas.append({
                        "clase": k[0], "metodo": k[1], "estado": ESTADOS.get(codigo, "fallida"),
                        "tiempo_ms": int((time.time() - t_ini.get(k, time.time())) * 1000),
                        "inicio_ms": int(t_ini.get(k, time.time()) * 1000),
                        "mensaje_fallo": (valores.get("stack", "").split("\n")[0])[:500] if codigo != 0 else "",
                        "log": (valores.get("stream", "") + ("\n" + valores["stack"][:4000] if valores.get("stack") else "")).strip(),
                    })
                valores, clave = {}, None
            elif s.startswith("INSTRUMENTATION_STATUS: "):
                clave, _, v = s[len("INSTRUMENTATION_STATUS: "):].partition("=")
                valores[clave] = v
            elif s.startswith("INSTRUMENTATION_"):
                clave = None
            elif clave:
                valores[clave] += "\n" + s
        p.wait()
    return pruebas, time.time() - t0


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("-n", type=int, default=5, help="número de corridas (5)")
    ap.add_argument("-o", "--salida", type=Path)
    ap.add_argument("--instalar", action="store_true")
    a = ap.parse_args()
    if a.n < 1:
        ap.error("-n debe ser >= 1")
    disp = dispositivo()
    commit = git("rev-parse", "--short", "HEAD") + ("-con-cambios" if git("status", "--porcelain", "--untracked-files=no") else "")
    destino = a.salida or REPO / "pruebas" / "resultados" / f"{datetime.now():%Y-%m-%d_%H%M%S}_{commit}_celular"
    destino.mkdir(parents=True, exist_ok=True)
    if a.instalar:
        r = subprocess.run([GRADLEW, ":app:installDebug", ":app:installDebugAndroidTest", "--console=plain", "-q"],
                           cwd=REPO, env={**os.environ, "JAVA_HOME": JAVA_HOME})
        if r.returncode:
            sys.exit("No se pudo instalar (si dice INSTALL_FAILED_UPDATE_INCOMPATIBLE, desinstala la app del celular).")
    (destino / "entorno.txt").write_text(
        f"fecha: {datetime.now().isoformat(timespec='seconds')}\ncommit: {git('rev-parse', 'HEAD')} ({git('rev-parse', '--abbrev-ref', 'HEAD')})\n"
        f"celular: {disp['modelo']} · Android {disp['android']} (SDK {disp['sdk']})\ncorridas: {a.n}\n"
        f"comando: adb shell am instrument -w -r {RUNNER}\n", encoding="utf-8")

    for k in range(1, a.n + 1):
        print(f"== Corrida {k} de {a.n} (celular {disp['modelo']}) ==", flush=True)
        carpeta = destino / f"run-{k}"
        carpeta.mkdir(exist_ok=True)
        pruebas, dur = correr_instrumentacion(carpeta)
        tmp = Path(tempfile.mkdtemp(prefix="metrik_cel_"))
        adb("pull", DIR_DISP, str(tmp))
        origen = tmp / "evidencias"
        meta = {}
        if origen.exists():
            for js in origen.glob("*.json"):
                d = json.loads(js.read_text(encoding="utf-8"))
                meta[(d.get("clase"), d.get("metodo"))] = d
            shutil.copytree(origen, carpeta / "evidencias", dirs_exist_ok=True)
        shutil.rmtree(tmp, ignore_errors=True)
        for t in pruebas:
            t["meta"] = meta.get((t["clase"], t["metodo"]), {})
        c = lambda e: sum(1 for t in pruebas if t["estado"] == e)  # noqa: E731
        ini = min((t["inicio_ms"] for t in pruebas), default=int(time.time() * 1000))
        (carpeta / "corrida.json").write_text(json.dumps({
            "tarea": f"am instrument {RUNNER}", "inicio_ms": ini, "fin_ms": ini + int(dur * 1000), "total": len(pruebas),
            "aprobadas": c("aprobada"), "fallidas": c("fallida"), "omitidas": c("omitida"), "pruebas": pruebas,
        }, ensure_ascii=False, indent=1), encoding="utf-8")
        print(f"   {len(pruebas)} pruebas · {c('aprobada')} aprobadas · {c('fallida')} fallidas", flush=True)

    r = subprocess.run([sys.executable, str(REPO / "scripts" / "pruebas_a_json.py"), "--desde", str(destino), "-o", str(destino),
                        "--comando", f"adb shell am instrument -w -r {RUNNER}  [celular {disp['modelo']}, Android {disp['android']}]",
                        "--proyecto", "MetriK (app Android): pruebas en el celular (FC, FE, Room)"])
    return r.returncode


if __name__ == "__main__":
    sys.exit(main())
