#!/usr/bin/env bash
# Corre las pruebas JVM de la app (unitarias FU e integración FI) N veces con Gradle y guarda los reportes
# ORIGINALES de cada corrida, para que cada número del informe tenga su respaldo y se pueda repetir.
#
# Uso (desde la raíz del repo frontend, en Git Bash):
#   scripts/correr_pruebas_app.sh            # 5 corridas
#   scripts/correr_pruebas_app.sh -n 3 -o /c/ruta/salida
#
#   -n  número de corridas (5)
#   -o  carpeta base de salida (../evidencias/corridas, fuera del repo)
#
# Cada corrida queda en <salida>/<fecha>_<commit>_app-jvm/run-<k>/:
#   TEST-*.xml (JUnit de Gradle, uno por clase) · html/ (reporte de Gradle) · gradle.log (consola completa)
# --rerun obliga a Gradle a ejecutar todas las pruebas cada vez (sin reutilizar resultados en caché).
# Al final, si está el repo backend al lado, su scripts/resumir_corridas.py escribe resumen.md y resumen.csv.
set -euo pipefail

N=5
REPO="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SALIDA_BASE="$(cd "$REPO/.." && pwd)/evidencias/corridas"

while getopts "n:o:h" opt; do
  case "$opt" in
    n) N="$OPTARG" ;;
    o) SALIDA_BASE="$OPTARG" ;;
    *) sed -n '2,16p' "$0"; exit 2 ;;
  esac
done
[[ "$N" =~ ^[1-9][0-9]*$ ]] || { echo "-n debe ser un entero positivo" >&2; exit 2; }

if [[ -z "${JAVA_HOME:-}" && -d "/c/Program Files/Android/Android Studio/jbr" ]]; then
  export JAVA_HOME="C:\\Program Files\\Android\\Android Studio\\jbr"
fi

COMMIT="$(git -C "$REPO" rev-parse --short HEAD)"
[[ -z "$(git -C "$REPO" status --porcelain)" ]] || COMMIT="${COMMIT}-con-cambios"
OUT="$SALIDA_BASE/$(date +%Y-%m-%d_%H%M%S)_${COMMIT}_app-jvm"
RESULTS="$REPO/app/build/test-results/testDebugUnitTest"
REPORT="$REPO/app/build/reports/tests/testDebugUnitTest"
mkdir -p "$OUT"

{
  echo "fecha_inicio: $(date -Iseconds)"
  echo "commit: $COMMIT ($(git -C "$REPO" rev-parse --abbrev-ref HEAD))"
  echo "corridas: $N"
  echo "comando: ./gradlew :app:testDebugUnitTest --rerun --console=plain"
  echo "JAVA_HOME: ${JAVA_HOME:-(del sistema)}"
} >"$OUT/entorno.txt"

FALLIDAS=0
for k in $(seq 1 "$N"); do
  RUN="$OUT/run-$k"
  mkdir -p "$RUN"
  rm -rf "$RESULTS" "$REPORT"
  echo "== Corrida $k de $N =="
  set +e
  (cd "$REPO" && ./gradlew :app:testDebugUnitTest --rerun --console=plain) >"$RUN/gradle.log" 2>&1
  code=$?
  set -e
  cp "$RESULTS"/TEST-*.xml "$RUN"/ 2>/dev/null || echo "   (sin reportes XML: ver gradle.log)"
  if [[ -d "$REPORT" ]]; then cp -r "$REPORT" "$RUN/html"; fi
  [[ $code -eq 0 ]] || FALLIDAS=$((FALLIDAS + 1))
  echo "   → código de salida $code"
done
echo "fecha_fin: $(date -Iseconds)" >>"$OUT/entorno.txt"

RESUMIR="$REPO/../backend/scripts/resumir_corridas.py"
RESUMEN=0
if [[ -f "$RESUMIR" ]]; then
  set +e
  PYTHONIOENCODING=utf-8 python "$RESUMIR" "$OUT"
  RESUMEN=$?
  set -e
else
  echo "No se encontró $RESUMIR: clona el repo backend al lado para generar resumen.md"
fi
echo
echo "Reportes en: $OUT"
echo "Corridas con fallas: $FALLIDAS de $N"
exit $((FALLIDAS > 0 || RESUMEN != 0))
