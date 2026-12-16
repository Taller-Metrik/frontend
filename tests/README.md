# Pruebas de código de la app (JUnit · Gradle)

El proyecto tiene **solo estos 7 tipos de prueba** (y ninguno más). Misma organización que `backend/tests/`, adaptada a
Android/Kotlin. Todo lo de `tests/` corre en la JVM, sin celular ni red.

| Tipo | Prefijo del ID | Carpeta | Qué comprueba |
| --- | --- | --- | --- |
| Humo | FH | `tests/smoke/` (+ `app/src/androidTest/.../smoke` en el celular) | Lo mínimo funciona: cálculo, suavizado, cliente HTTP, la app abre |
| Unitaria | FU | `tests/unit/` y `app/src/test/` | Una pieza de lógica aislada (geometría, GPS, sensores, ViewModels) |
| Caja blanca | FB | `tests/whitebox/` | Ramas y límites internos de `Geometry.kt` y `Smoothing.kt`, diseñadas leyendo el código |
| Caja negra | FC | `app/src/androidTest/.../blackbox` (celular) | Entradas y salidas de la pantalla: clases de equivalencia y valores límite |
| Integración | FI | `tests/integration/` y `app/src/test/.../data` | Repositorio + Retrofit + serialización contra la API simulada |
| Funcional | FF | `tests/functional/` (JVM) y `app/src/androidTest/.../functional` (celular) | Flujos completos de usuario |
| Carga | FL | `tests/load/` | El cliente ante muchas llamadas simultáneas (no mide al backend real) |

```
tests/
├── unit/  integration/  functional/  smoke/  load/  whitebox/   ← un tipo por carpeta
├── support/   setup compartido (equivale a conftest.py/helpers.py): fakes, repositorios en memoria, sesión de ejemplo
└── fixtures/  datos de ejemplo (JSON) leídos como recursos de prueba
```

`app/build.gradle.kts` agrega estas carpetas a las pruebas JVM (`sourceSets["test"]`): lo nuevo se escribe aquí. Las
pruebas que ya existían siguen en `app/src/test/java/com/metrik/app/` (moverlas reescribiría el historial y chocaría
con las demás ramas). Las capturas de diseño (`screenshots/DesignScreenshotsTest`) **no son un tipo de prueba**: generan
imágenes y el visor las muestra como «Sin clasificar».

Cada prueba lleva `@Evidencia(id, nombre, requisito, entrada, esperado…)` y la regla `EvidenceRule`; Gradle además
escribe `app/build/pruebas-json/corrida.json` con el estado, el tiempo y el log reales de cada prueba.

## Cómo correrlas

```bash
./gradlew :app:testDebugUnitTest --rerun                 # una vez, todas
scripts/correr_pruebas.sh -n 5 -g todas                  # 5 corridas → resultados.json, resumen.md/csv, README por prueba, visor.html
scripts/correr_pruebas.sh -n 3 -g humo                   # -g: todas | humo | unitarias | caja-blanca | integracion | funcionales | carga
python scripts/pruebas_celular.py -n 5                   # en el celular: humo, caja negra, funcionales e integración Room
```

Los reportes originales de cada corrida quedan fuera del repo en `../evidencias/`. Detalle en `pruebas/README.md`.
**Cobertura:** `./gradlew :app:createDebugUnitTestCoverageReport -Pcobertura` (JaCoCo); resultado y reporte en `docs/PRUEBAS.md` y `evidencias/frontend/cobertura/`.
