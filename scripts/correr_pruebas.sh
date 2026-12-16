#!/usr/bin/env bash
# Corre las pruebas JVM de la app (Gradle) N veces y guarda los reportes ORIGINALES de cada corrida.
# Mismo flujo que backend/scripts/correr_pruebas.sh: N corridas, grupos, salida fuera del repo, resumen generado.
#
# Uso (desde frontend/, en Git Bash o Linux):
#   scripts/correr_pruebas.sh                       # 5 corridas, todas las pruebas
#   scripts/correr_pruebas.sh -n 3 -g unitarias
#
#   -n  número de corridas (5)
#   -g  todas | unitarias | integracion | funcionales | humo | carga | caja-blanca
#       (caja negra y las funcionales/humo del celular: scripts/pruebas_celular.py)
#   -o  carpeta de salida (../evidencias/frontend-jvm/<fecha>_<commit>, fuera del repo)
#
# Cada corrida queda en <salida>/run-<k>/ con:
#   corrida.json  (lo escribe Gradle: estado y tiempo de cada prueba) · TEST-*.xml (JUnit original) · gradle.log
# y en <salida>: entorno.txt · resultados.json · resumen.md · resumen.csv · visor.html (interfaz con las pruebas).
# Para entregar al profe, copiar resultados.json y visor.html a pruebas/resultados/ y commitear.
# Determinismo: --rerun fuerza a Gradle a ejecutar todo cada vez; las pruebas usan datos fijos (sin azar ni red).
set -euo pipefail

N=5
GRUPO=todas
REPO="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SALIDA=""
while getopts "n:g:o:h" opt; do
  case "$opt" in
    n) N="$OPTARG" ;;
    g) GRUPO="$OPTARG" ;;
    o) SALIDA="$OPTARG" ;;
    *) sed -n '2,18p' "$0"; exit 2 ;;
  esac
done
[[ "$N" =~ ^[1-9][0-9]*$ ]] || { echo "-n debe ser un entero positivo" >&2; exit 2; }
case "$GRUPO" in todas|unitarias|integracion|funcionales|humo|carga|caja-blanca) ;; *) echo "-g: todas | unitarias | integracion | funcionales | humo | carga | caja-blanca" >&2; exit 2 ;; esac

if [[ -z "${JAVA_HOME:-}" && -d "/c/Program Files/Android/Android Studio/jbr" ]]; then
  export JAVA_HOME="C:\\Program Files\\Android\\Android Studio\\jbr"
fi
COMMIT="$(git -C "$REPO" rev-parse --short HEAD)"
[[ -z "$(git -C "$REPO" status --porcelain --untracked-files=no)" ]] || COMMIT="${COMMIT}-con-cambios"
[[ -n "$SALIDA" ]] || SALIDA="$(cd "$REPO/.." && pwd)/evidencias/frontend-jvm/$(date +%Y%m%d-%H%M%S)_${COMMIT}"
mkdir -p "$SALIDA"

{
  echo "fecha: $(date -Iseconds)"
  echo "commit: $(git -C "$REPO" rev-parse HEAD) ($(git -C "$REPO" rev-parse --abbrev-ref HEAD))"
  echo "grupo: $GRUPO · corridas: $N"
  echo "python: $(python --version 2>&1)"
  echo "java: $("${JAVA_HOME:+$JAVA_HOME/bin/}java" -version 2>&1 | head -1)"
  echo "gradle: $(cd "$REPO" && ./gradlew --version --console=plain 2>/dev/null | grep -m1 '^Gradle')"
  echo "so: $(uname -s)"
} >"$SALIDA/entorno.txt"

PYTHONIOENCODING=utf-8 python "$REPO/scripts/pruebas_a_json.py" --ejecutar "$N" -g "$GRUPO" -o "$SALIDA"
