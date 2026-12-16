# Pruebas de la app Android (MetriK)

Documento de entrega · Taller de Proyectos · 17/12/2026. Todo número de este archivo sale de los reportes guardados en
`evidencias/`; nada se copió a mano ni se estimó.

> **Nota sobre los IDs.** El repositorio tiene 7 tipos de prueba: humo (FH), unitaria (FU), caja blanca (FB), caja negra (FC),
> integración (FI), funcional (FF) y carga (FL). Los funcionales en el celular se llaman **FF** y la prueba End-to-End es **FE-01**. La tabla de abajo se
> generó leyendo las anotaciones `@Evidencia` del código, así que es la lista real.

## Dispositivos y determinismo

- **Celular de referencia del proyecto:** Samsung Galaxy A25 5G (SM-A256E), Android 16.
- **Celular en el que se ejecutaron las pruebas de `androidTest` (2026-12-16):** **HONOR ABR-LX3, Android 15 (SDK 35)**, serie
  AQFS6R5225001988 (`evidencias/frontend/android-test/dispositivo.txt`). **No es el Galaxy A25**: los resultados de celular de este
  documento son de ese equipo. Si se repiten en el A25, reemplazar `android-test/` con esa corrida.
- **PC de las corridas JVM:** Windows 11, JDK de Android Studio (JBR), Gradle 9.8.2 (ver `entorno.txt` de cada corrida).
- **Determinismo:**
  - `--rerun` obliga a Gradle a ejecutar todas las pruebas en cada corrida (no reutiliza resultados en caché).
  - Las pruebas JVM usan datos fijos: sin azar, sin hora real y sin red. La API es un servidor simulado (MockWebServer) y los
    repositorios son fakes en memoria (`tests/support/`). Cada corrida se repite N = 3 veces y el resumen marca como *inestable*
    cualquier prueba con resultado distinto entre corridas (resultado: 0 inestables).
  - En el celular, las pruebas FC, FF, FH y FI-08/09 usan un backend simulado (`FakeBackend`) y un odómetro simulado
    (`SimulatedOdometrySource`: aula de 5 × 4 m a 1 m/s, semilla fija). No dependen del GPS, de los sensores ni de la red.
  - La prueba E2E (FE-01) usa el backend **real** (FastAPI) con una base SQLite desechable; lo único simulado es el odómetro
    (ARCore exige mover el celular). El usuario se crea en la propia prueba y el nombre del proyecto lleva un sufijo.
  - Para repetir las pruebas del celular, el equipo debe tener la pantalla encendida y desbloqueada (`adb shell svc power stayon usb`):
    con la pantalla bloqueada todas fallan con «No compose hierarchies found», que no es un fallo de la app.

## Resultados reales

Corrida JVM final: `scripts/correr_pruebas.sh -n 3 -g todas`, 2026-12-16, commit `752a877` con cambios sin confirmar (`entorno.txt`).
Resumen: [`evidencias/corridas/2026-12-16_752a877-con-cambios_app-jvm/resumen.md`](../evidencias/corridas/2026-12-16_752a877-con-cambios_app-jvm/resumen.md).
Pruebas de celular: `evidencias/frontend/android-test/` (`connected.log`, `reporte/`, `resultados-xml/`): 12 pruebas, 0 fallas.

| Tipo | Pruebas con ID | Aprobadas | Fallidas | Sin ejecutar | Omitidas |
|---|---|---|---|---|---|
| Unitaria (FU) | 96 | 95 | 0 | 0 | 1 |
| Integración (FI) | 18 | 18 | 0 | 0 | 0 |
| Caja blanca (FB) | 6 | 6 | 0 | 0 | 0 |
| Carga (FL) | 2 | 2 | 0 | 0 | 0 |
| Caja negra (FC) | 5 | 5 | 0 | 0 | 0 |
| Funcional (FF) | 6 | 6 | 0 | 0 | 0 |
| Humo (FH) | 4 | 4 | 0 | 0 | 0 |
| E2E (FE) | 1 | 1 | 0 | 0 | 0 |

- JVM: 3 corridas de 186 pruebas, 0 con fallas, 0 inestables, 66,3 ± 8,3 s por corrida (incluye 16 sin clasificar: capturas de diseño y otras sin ID).
- **Cobertura de código (caja blanca, JaCoCo)**, paquete `core.geometry`: instrucciones 95 % (138 de 2 769 sin cubrir), ramas 86 %;
  `Geometry` 100 % / 100 %, `Smoothing` 98 % / 88 %. Reporte en `evidencias/frontend/cobertura/`. Se genera con
  `./gradlew :app:createDebugUnitTestCoverageReport -Pcobertura`. No se presenta un porcentaje global de la app.
- `FU-102` está omitida por `@Ignore("reproduce falla; habilitar tras arreglo")`: es un fallo conocido del GPS (ida y vuelta por un
  puente angosto) que no se corrigió. No cuenta como aprobada.
- **Carga (FL):** miden el cliente de la app ante muchas llamadas simultáneas contra una API simulada, **no** al servidor real.
  La carga del servidor está en el repositorio del backend.
- **Agentes de IA:** no aplican. La app no incorpora un agente; el análisis ML es un modelo de clasificación del backend.

### Historial: primera corrida y qué falló

La primera corrida del día (`evidencias/corridas/2026-12-16_e972739_app-jvm_ANTES-de-correcciones/` y
`evidencias/frontend/android-test/corrida-1-con-fallas/`) tuvo 4 fallos de celular y 1 de JVM. Se conservan como evidencia.

| Prueba | Causa real | Corrección |
|---|---|---|
| FI-28 | `userMessage()` consumía el cuerpo del error: la 2.ª llamada daba «Error del servidor (422)» | `ApiClient.kt`: se lee una copia del cuerpo |
| FF-02 | La app lanzaba `NetworkOnMainThreadException` al exportar el DXF (leía los bytes en el hilo principal): **error real de la app** | `PlanRepositories.kt`: `withContext(Dispatchers.IO)` |
| FC-05 | La prueba suponía un único «100.0 mm»; el aula tiene dos muros de 5 m | `BlackBoxTest.kt`: se comprueba que aparece en los 2 muros |
| FF-01, FF-03 | La app instalada en el celular tenía una base Room en versión 2 | Reinstalación con base limpia; no era un fallo del código |

## Cómo correr cada grupo

| Qué | Comando | Dónde quedan los logs |
|---|---|---|
| Todas las JVM, N corridas | `scripts/correr_pruebas.sh -n 3 -g todas -o evidencias/corridas/<fecha>_<commit>_app-jvm` | esa carpeta: `run-k/gradle.log`, `run-k/TEST-*.xml`, `entorno.txt`, `resumen.md/csv`, `resultados.json`, `visor.html` |
| Un grupo JVM | `scripts/correr_pruebas.sh -n 1 -g unitarias` (también `integracion`, `caja-blanca`, `funcionales`, `humo`, `carga`) | `../evidencias/frontend-jvm/<fecha>_<commit>/` (fuera del repo si no se pasa `-o`) |
| Cobertura (caja blanca) | `./gradlew :app:createDebugUnitTestCoverageReport -Pcobertura` | `app/build/reports/coverage/` (copiado a `evidencias/frontend/cobertura/`) |
| Capturas por prueba | `python scripts/generar_evidencias_android.py` (`--solo-jvm` sin celular) | `../evidencias/frontend/` (copiado a `evidencias/frontend/`) |
| Compilar las pruebas de celular | `./gradlew :app:compileDebugAndroidTestKotlin` | `evidencias/frontend/android-test/compilacion.log` |
| Pruebas de celular (FC, FF, FH-04, FI-08/09, FE-01) | `./gradlew :app:connectedDebugAndroidTest` | `evidencias/frontend/android-test/` |

En Windows hace falta `JAVA_HOME` del JBR de Android Studio (Git Bash): `export JAVA_HOME="C:\\Program Files\\Android\\Android Studio\\jbr"`.

### E2E contra el backend real (FE-01)

```bash
# 1. Backend (repo backend, con su .venv) en el puerto 8000, con una base SQLite desechable
cd ../backend
DATABASE_URL="sqlite+aiosqlite:///C:/ruta/e2e.db" SECRET_KEY="clave-solo-para-pruebas-e2e-de-al-menos-32-caracteres" \
  .venv/Scripts/python.exe -m uvicorn app.main:app --host 127.0.0.1 --port 8000 &
# 2. El celular alcanza la PC por USB
adb reverse tcp:8000 tcp:8000
# 3. Ejecutar solo el E2E
cd ../frontend
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.metrik.app.e2e.FlujoE2ETest
```


## Tabla de pruebas

El estado es el de la corrida del 2026-12-16 en la PC; «Pendiente (celular)» = no ejecutada todavía.

| ID | Tipo | Archivo (bajo `app/src/` o `tests/`) | Qué verifica | Comando | Estado |
|---|---|---|---|---|---|
| FU-01 | Unitaria | `test/java/com/metrik/app/core/geometry/GeometryTest.kt` | Área por Shoelace en la app (rectángulo y L): Verificar que el cálculo offline de la app coincide con el del backend. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-02 | Unitaria | `test/java/com/metrik/app/core/geometry/GeometryTest.kt` | Ángulos interiores y vértice cóncavo: Verificar la detección del vértice cóncavo en ambos sentidos de recorrido. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-03 | Unitaria | `test/java/com/metrik/app/core/geometry/GeometryTest.kt` | Distancias Euclidiana y Manhattan: 5.0 m y 7.0 m | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-04 | Unitaria | `test/java/com/metrik/app/core/geometry/GeometryTest.kt` | Polígono autointersectado y menos de 3 vértices: isSimple=false y GeometryException | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-05 | Unitaria | `test/java/com/metrik/app/core/geometry/GeometryTest.kt` | Suavizado de un recorrido rectangular con ruido: Verificar que el trazo ruidoso de un aula queda como rectángulo con ángulos de 90°. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-06 | Unitaria | `test/java/com/metrik/app/core/geometry/GeometryTest.kt` | Suavizado de ambientes cóncavos (L y U): L: 6 vértices (1 cóncavo); U: 8 vértices (2 cóncavos); área 24 m² ± 2 % | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-07 | Unitaria | `test/java/com/metrik/app/core/geometry/GeometryTest.kt` | Recorrido que no se cierra: closed=false y polígono de 4 vértices con 20 m² | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-08 | Unitaria | `test/java/com/metrik/app/core/geometry/GeometryTest.kt` | Ajuste de giro del giroscopio a 90°: 90°, 90°, -90°, 180°, 60° | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-09 | Unitaria | `test/java/com/metrik/app/core/geometry/GeometryTest.kt` | Escalas y sugerencia para A3: 100 mm y 10 mm; aula 1:25; terreno 1:500 | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-10 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | Odómetro acumula distancia y descarta temblor: Verificar que el odómetro suma la distancia del tramo como una rueda e ignora el temblor < 5 mm. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-11 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | Tiempo sin seguimiento y relocalización: Verificar que se mide el tiempo sin seguimiento de ARCore y que un salto > 1 m no suma distancia. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-12 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | Giro entre esquinas con cruce de ±180°: Verificar que el rumbo del giroscopio se desenrolla y el giro se ajusta a 90°. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-13 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | Detector de pasos del acelerómetro: Verificar el conteo de pasos con una señal de caminata simulada de 2 pasos/s durante 10 s. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-14 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | GPS: Haversine, proyección y margen de error: Verificar los cálculos GPS del celular: distancia geodésica, CEP con lecturas quietas y decisión de calibrar. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-15 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | Área de un terreno con lecturas GPS: Verificar el área en el celular a partir de un recorrido GPS de 100×60 m, descartando lecturas imprecisas. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-16 | Unitaria | `test/java/com/metrik/app/feature/ViewModelsTest.kt` | Validación del formulario de login: Verificar que el ViewModel no llama al servidor si el correo o la contraseña son inválidos. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-17 | Unitaria | `test/java/com/metrik/app/feature/ViewModelsTest.kt` | Error del servidor visible en el login: error mostrado y success=false | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-18 | Unitaria | `test/java/com/metrik/app/feature/ViewModelsTest.kt` | Recorrido completo en el ViewModel de medición: Verificar iniciar → esquinas → finalizar → guardar con el odómetro de demostración (aula 5×4 m). | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-19 | Unitaria | `test/java/com/metrik/app/feature/ViewModelsTest.kt` | Recorrido demasiado corto: Fase FINISHED con mensaje de error y sin plano | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-20 | Unitaria | `test/java/com/metrik/app/feature/ViewModelsTest.kt` | GPS: calibración y área en el ViewModel: Verificar calibrar (lecturas quietas) → recorrer → finalizar → guardar en modo exterior. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-21 | Unitaria | `test/java/com/metrik/app/feature/ViewModelsTest.kt` | Plano: medidas en papel y nombre del DXF: 1:50 → [100, 80, 100, 80] mm; 1:100 → [50, 40, 50, 40] mm; archivo metrik_aula_nandu_2_1-100.dxf | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-22 | Unitaria | `test/java/com/metrik/app/feature/ViewModelsTest.kt` | Validadores de entrada (correo, contraseña, lecturas, modo): Verificar las reglas puras que usan las pantallas. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-23 | Unitaria | `test/java/com/metrik/app/feature/CalibrationAndTransportTest.kt` | Filtro GPS según el transporte: Verificar que cada transporte descarta lecturas imposibles o imprecisas para su velocidad. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-24 | Unitaria | `test/java/com/metrik/app/feature/CalibrationAndTransportTest.kt` | Calibración del largo de paso: Verificar que el largo de paso se calcula con la distancia real y se guarda en el celular y en el servidor. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-25 | Unitaria | `test/java/com/metrik/app/core/geometry/GeometryTest.kt` | Cierre del recorrido con tolerancia adaptativa: Verificar que la app reconoce la vuelta al inicio con deriva o pasándose del inicio, igual que el backend. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-26 | Unitaria | `test/java/com/metrik/app/core/geometry/GeometryTest.kt` | Recorrido que empieza a mitad de una pared: Verificar que el plano de la app no se deforma si se empieza a caminar a mitad de una pared. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-27 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | Saltos del seguimiento por velocidad imposible: Verificar que un salto de posición imposible al caminar (piso liso, ARCore se relocaliza) no suma distancia. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-28 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | Deriva al recuperar el seguimiento no suma distancia: Verificar que, quieto, la pose corrida de ARCore al recuperar el seguimiento se reengancha sin sumar metros. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-29 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | Calibración de ARCore antes de medir: Verificar que la pose solo se usa tras 1,5 s de seguimiento continuo y que una pérdida reinicia la espera. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-30 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | Avisos sin parpadeo: Verificar que un aviso de ARCore solo se muestra si se mantiene 0,7 s y que los cambios de un frame se ignoran. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-31 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | Quieto con balanceo no suma distancia: Verificar que el balanceo natural del cuerpo estando quieto (±4 cm) no suma metros y que caminar sí se mide completo. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-32 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | Altura del piso sin plano de ARCore: Verificar que la altura del piso se estima con la nube de puntos aunque ARCore no declare un plano, ignorando una mesa y puntos sueltos, y que un plano real tiene prioridad. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-33 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | Mira sobre el piso: Verificar dónde toca el piso el rayo de la mira y que se descarta si apunta al horizonte o muy lejos. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-34 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | Mira: temblor quieto no suma, barrido deliberado sí: Verificar que, con la persona quieta, el temblor de la mira (±5 cm) no suma y que llevar la mira 1 m a lo largo de la pared sí suma, como una rueda empujada. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-35 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | Cortes breves del seguimiento no traban la calibración: Verificar que cortes del seguimiento de un instante (< 0,3 s) no reinician la espera de calibración. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-36 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | Piso estimado en superficies sin textura: Verificar que sin plano ni puntos se puede estimar el piso por la altura del celular y que los datos reales lo reemplazan. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-37 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | Tras un salto de la mira se sigue midiendo: Verificar que, caminando, un salto brusco de la mira (inclinar el celular rápido) se descarta pero la medición continúa al instante. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-38 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | GPS: se recupera de un ancla falsa (rebote de señal): Verificar que si la primera lectura aceptada era un rebote, las lecturas buenas siguientes no quedan bloqueadas como 'salto imposible'. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-39 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | GPS: punto de partida desde la calibración: Verificar que el punto de partida es el promedio ponderado por precisión de las lecturas quietas y que una lectura imprecisa pesa poco. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-40 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | GPS: quieto no avanza aunque la señal pasee: Verificar que, quieto, las lecturas que 'pasean' varios metros no agregan recorrido: a pie por falta de pasos y en vehículo por el avance mínimo. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-41 | Unitaria | `test/java/com/metrik/app/sensors/SensorsTest.kt` | GPS a pie: pasos + brújula corregidos con GPS: Verificar que la combinación sigue la caminata con línea continua y que el GPS corrige los errores de los pasos (largo de paso y brújula). | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-42 | Unitaria | `test/java/com/metrik/app/feature/ViewModelsTest.kt` | GPS a pie en el ViewModel: quieto no avanza, caminando dibuja cada paso: Verificar con el ViewModel completo que sin pasos el GPS que pasea no mueve el recorrido y que cada paso con brújula agrega un punto. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-43 | Unitaria | `test/java/com/metrik/app/gps/GpsPrecisionTest.kt` | Resumen de la calidad de señal GNSS: Verificar que se cuentan los satélites usados en la solución y se promedia el C/N0 de los 4 más fuertes. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-44 | Unitaria | `test/java/com/metrik/app/gps/GpsPrecisionTest.kt` | Fijación de una esquina con descarte de saltos: Verificar el promedio ponderado y el descarte de lecturas a más de 3σ (mismo algoritmo que el backend). | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-45 | Unitaria | `test/java/com/metrik/app/gps/GpsPrecisionTest.kt` | Incertidumbre del área de un cuadrado: Verificar σ_A² = ¼ Σ σᵢ² dᵢ² en el celular con el caso cerrado σ_A = √2·σ·L. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-46 | Unitaria | `test/java/com/metrik/app/gps/GpsPrecisionTest.kt` | Polígono con esquinas fijadas y cierre: Verificar que el celular arma el terreno con las esquinas fijadas y mide el error de cierre. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-47 | Unitaria | `test/java/com/metrik/app/gps/GpsPrecisionTest.kt` | Datos nuevos de la lectura GPS en el JSON del backend: Verificar que vertex_id, satellites y cn0_dbhz se envían solo cuando existen (compatibilidad). | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-48 | Unitaria | `test/java/com/metrik/app/feature/GpsCornersViewModelTest.kt` | Terreno a pie con esquinas al toque y cierre en la partida: Verificar el flujo nuevo: medir precisión al inicio, caminar con pasos + brújula, tocar «Esquina» al  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-49 | Unitaria | `test/java/com/metrik/app/feature/GpsCornersViewModelTest.kt` | Un toque doble en la misma esquina no la duplica: Verificar que tocar «Esquina» dos veces sin haber caminado solo cuenta una esquina. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-50 | Unitaria | `test/java/com/metrik/app/feature/GpsCornersViewModelTest.kt` | Sin esquinas marcadas se usa el recorrido continuo: Verificar que, si el usuario no marca esquinas, el terreno sale igual del recorrido (cerrado en la partida). | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-65 | Unitaria | `test/java/com/metrik/app/gps/GpsQuietoTest.kt` | Pasos solo en racha de caminata: Verificar que un movimiento aislado del celular (mirar la pantalla, girar la muñeca) no cuenta como  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-66 | Unitaria | `test/java/com/metrik/app/gps/GpsQuietoTest.kt` | Quieto a pie: ni pasos falsos ni paseo del GPS: Verificar que, quieto con el celular en la mano, el recorrido no avanza aunque haya picos del  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-67 | Unitaria | `test/java/com/metrik/app/gps/GpsQuietoTest.kt` | Quieto con GPS solo: el Doppler frena el paseo: Verificar que, sin pasos (sin brújula, o en bici, moto o carro), las lecturas con velocidad Doppler  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-70 | Unitaria | `test/java/com/metrik/app/gps/GpsSenalTest.kt` | La medición de precisión espera señal de exterior: Verificar que, bajo techo (precisión peor que 6 m), las lecturas no cuentan para la medición de  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-71 | Unitaria | `test/java/com/metrik/app/gps/GpsSenalTest.kt` | Recorrido demasiado pequeño para GPS: Verificar que, si lo recorrido no es claramente mayor que el error del GPS, no se dibuja un polígono  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-72 | Unitaria | `test/java/com/metrik/app/gps/GpsSenalTest.kt` | Terreno GPS que se cruza consigo mismo: Verificar que se avisa cuando el recorrido forma un polígono cruzado (por ejemplo, ida y vuelta en cruz). | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-73 | Unitaria | `test/java/com/metrik/app/gps/GpsCierreTest.kt` | La cola final no cruza el terreno: Verificar que, al volver al punto de partida, las lecturas posteriores (por ejemplo, con la señal  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-74 | Unitaria | `test/java/com/metrik/app/gps/GpsCierreTest.kt` | Cierre exacto en el punto de partida: Verificar que el recorrido termina exactamente en el punto de partida: la diferencia de cierre se  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-75 | Unitaria | `test/java/com/metrik/app/gps/GpsTraverseTest.kt` | Poligonal ajustada a las esquinas y cerrada en la partida: Verificar que, con las esquinas marcadas, el GPS de cada tramo y la posición GPS promediada en 3 de ellas,  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-76 | Unitaria | `test/java/com/metrik/app/gps/GpsTraverseTest.kt` | No se fuerza el cierre si no se volvió a la partida: Verificar que, si el recorrido termina lejos del punto de partida, no se reparte un cierre inexistente. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-77 | Unitaria | `test/java/com/metrik/app/gps/GpsTraverseTest.kt` | Rumbo promedio del paso (media circular): Verificar que el rumbo de cada paso se promedia sin el salto de ±180° (el balanceo del brazo da  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-79 | Unitaria | `test/java/com/metrik/app/feature/GpsCornersViewModelTest.kt` | Esquinas al toque solo con GPS (bici, moto, carro): Verificar que sin pasos (solo GPS) las esquinas al toque también anclan el polígono y cierran en la partida. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-81 | Unitaria | `test/java/com/metrik/app/gps/GpsInicioTest.kt` | El trazo no salta al empezar a corregir con GPS: Verificar que, cuando el GPS empieza a corregir el giro y la escala de los pasos, el trazo en  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-82 | Unitaria | `test/java/com/metrik/app/gps/GpsInicioTest.kt` | Brújula recién encendida al empezar: Verificar que un desvío fuerte de la brújula en los primeros pasos (magnetómetro sin asentar) no  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-83 | Unitaria | `test/java/com/metrik/app/feature/GpsArranqueViewModelTest.kt` | Brújula encendida desde la medición de precisión: Verificar que la brújula se enciende al medir la precisión (se asienta mientras la persona está quieta)  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-84 | Unitaria | `test/java/com/metrik/app/feature/GpsArranqueViewModelTest.kt` | Una lectura GPS vieja al empezar no entra al recorrido: Verificar que una lectura con hora anterior a la partida (ubicación guardada o atrasada) se descarta  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-85 | Unitaria | `test/java/com/metrik/app/gps/GpsInicioTest.kt` | La partida queda fija mientras se recorre: Verificar que el punto de partida (medido quieto al inicio) no se mueve cuando el GPS corrige el  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-86 | Unitaria | `test/java/com/metrik/app/feature/GpsCornersViewModelTest.kt` | Brújula torcida al empezar: el terreno final sale bien: Verificar que, con la partida fija, un desvío fuerte de la brújula en los primeros pasos no estropea  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-95 | Unitaria | `test/java/com/metrik/app/gps/GpsArranqueGateTest.kt` | La partida no se corre con el arranque del GPS: Verificar que las primeras lecturas tras encender el GPS (corridas aunque informen buena precisión)  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-96 | Unitaria | `test/java/com/metrik/app/gps/GpsArranqueGateTest.kt` | Sin lecturas de Wi-Fi o red celular ni de calentamiento en la partida: Verificar que las lecturas de los primeros 5 s y las que no traen datos de satélites (Wi-Fi o red  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-97 | Unitaria | `test/java/com/metrik/app/gps/GpsArranqueGateTest.kt` | Un rebote en la medición de precisión no mueve la partida: Verificar que la partida es un centro robusto: un rebote de 15 m entre lecturas buenas se descarta. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-98 | Unitaria | `test/java/com/metrik/app/gps/GpsArranqueGateTest.kt` | El dibujo sigue la caminata aunque el GPS llegue atrasado: Verificar que cada lectura GPS se compara con donde estaban los pasos cuando se tomó (no con el último  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-99 | Unitaria | `test/java/com/metrik/app/gps/GpsPuenteTest.kt` | Un puente angosto no se cruza al cerrar: Verificar que, en un lugar más angosto que el error del GPS, el ajuste final no cruza un lado sobre el  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-100 | Unitaria | `test/java/com/metrik/app/gps/GpsPuenteTest.kt` | Llegar a la partida cierra aunque el GPS del final esté corrido: Verificar que al volver a la partida y tocar Finalizar no sale «No terminaste en el punto de partida»  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-101 | Unitaria | `test/java/com/metrik/app/feature/ScaledMapTest.kt` | Plano importado a escala: 1 cm del plano = 1 m del terreno a 1:100: Verificar que un plano escaneado a escala se lleva a metros con su escala y hoja, que cada lindero se  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-102 | Unitaria | `test/java/com/metrik/app/gps/GpsIdaVueltaTest.kt` | Ida y vuelta por un puente: el final queda limpio: Verificar que, al volver por el mismo puente angosto y marcar esquinas de más junto a la partida, el  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Omitida (@Ignore) |
| FU-103 | Unitaria | `test/java/com/metrik/app/gps/GpsIdaVueltaTest.kt` | Ida y vuelta por un puente: valores actuales del final (línea base): Documentar con el código actual las métricas del final de una medición de ida y vuelta por un puente  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-104 | Unitaria | `test/java/com/metrik/app/gps/GpsCornerCleanupTest.kt` | Esquinas espurias al final: zigzag, doble toque y en la partida: Verificar que las esquinas marcadas de más al volver a la partida (sobre la recta de vuelta, en zigzag,  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-105 | Unitaria | `test/java/com/metrik/app/gps/GpsCornerCleanupTest.kt` | Las esquinas reales no se descartan: Verificar que la limpieza no toca esquinas reales: el escalón de 4,62 m del rectángulo del video (giros  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-106 | Unitaria | `test/java/com/metrik/app/gps/GpsCierreRepartoTest.kt` | El cierre se corrige donde la brújula se desvió (al final): Verificar que, cuando la brújula se desvía cada vez más con lo caminado (vuelta por el puente al final),  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-107 | Unitaria | `test/java/com/metrik/app/gps/GpsCierreRepartoTest.kt` | Sin deriva de la brújula el resultado no cambia: Verificar que estimar la deriva del rumbo no altera una medición sin deriva (rectángulo o terreno  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-108 | Unitaria | `test/java/com/metrik/app/gps/GpsCorridorTest.kt` | La vuelta por el mismo puente queda paralela a la ida, sin zigzag: Verificar que, si se va y se vuelve por el mismo lugar angosto, la vuelta queda como una franja limpia  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-109 | Unitaria | `test/java/com/metrik/app/gps/GpsCorridorTest.kt` | Sin ida y vuelta por el mismo lugar, la figura no cambia: Verificar que la regularización del corredor solo actúa cuando hay ida y vuelta por el mismo lugar:  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-110 | Unitaria | `test/java/com/metrik/app/gps/GpsRegresionTest.kt` | El ajuste GPS no empeora las mediciones que ya salen bien: Guardia de regresión: fijar el resultado actual del ajuste final (vértices, área, cierre) en recorridos  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-111 | Unitaria | `test/java/com/metrik/app/feature/GpsCornerTapTest.kt` | Al volver a la partida, «Esquina» pide Finalizar y un doble toque no suma esquinas: Prevenir el final en zigzag del video del puente (esquinas 8, 9 y 10 a pocos metros entre sí y de la  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-112 | Unitaria | `test/java/com/metrik/app/gps/GpsFinalPipelineTest.kt` | El final del video «puente parque» sale limpio con la cadena completa: Verificar que, con las esquinas de más marcadas al volver por el puente, la figura final no tiene  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-113 | Unitaria | `test/java/com/metrik/app/feature/GpsCornerTapTest.kt` | Puente angosto: los lados de menos de 2 m se marcan y llegan al plano: El puente del profesor tiene lados de menos de 2 m: antes el toque se descartaba («Esquina ignorada:  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-114 | Unitaria | `test/java/com/metrik/app/feature/GpsCornerTapTest.kt` | Deshacer la última esquina: Una esquina marcada por error se quita con «Deshacer» sin empezar de nuevo (antes no había forma). | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-115 | Unitaria | `test/java/com/metrik/app/gps/GpsCornerCleanupTest.kt` | La limpieza final respeta las esquinas confirmadas (lados de menos de 2 m): En el puente del profesor (franja de 1,4 m de ancho) la última esquina queda a 1,4 m de la partida: la  | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-120 | Unitaria | `tests/unit/PoligonosValidacionTest.kt` | Error de área y perímetro: rectángulo (antes y después de suavizar): Medir el error contra el valor exacto antes y después del suavizado. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-121 | Unitaria | `tests/unit/PoligonosValidacionTest.kt` | Error de área y perímetro: ambiente en L (cóncavo): Medir el error en un polígono cóncavo ortogonal. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-122 | Unitaria | `tests/unit/PoligonosValidacionTest.kt` | Error de área y perímetro: ambiente en U (cóncavo): Medir el error en un polígono cóncavo ortogonal con dos entrantes. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-123 | Unitaria | `tests/unit/PoligonosValidacionTest.kt` | Error de área y perímetro: triángulo (convexo no ortogonal): Medir el error en un polígono con ángulos distintos de 90°. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-124 | Unitaria | `tests/unit/PoligonosValidacionTest.kt` | Error de área y perímetro: trapecio (convexo): Medir el error en un polígono convexo con lados oblicuos. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-125 | Unitaria | `tests/unit/PoligonosValidacionTest.kt` | Error de área y perímetro: hexágono regular (convexo): Medir el error en un polígono regular de 6 lados. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FU-126 | Unitaria | `tests/unit/PoligonosValidacionTest.kt` | Error de área y perímetro: estrella de 5 puntas (cóncavo): Medir el error en el caso más adverso pedido: estrella de 5 puntas. | `scripts/correr_pruebas.sh -n 1 -g unitarias` | Aprobada |
| FI-01 | Integración | `test/java/com/metrik/app/data/ApiIntegrationTest.kt` | Login: formulario, token guardado y cabecera Authorization: Verificar que el login envía form-urlencoded, guarda el token y lo usa en la siguiente petición. | `scripts/correr_pruebas.sh -n 1 -g integracion` | Aprobada |
| FI-02 | Integración | `test/java/com/metrik/app/data/ApiIntegrationTest.kt` | Mensaje de error del backend: Verificar que los errores HTTP de FastAPI se muestran en español al usuario. | `scripts/correr_pruebas.sh -n 1 -g integracion` | Aprobada |
| FI-03 | Integración | `test/java/com/metrik/app/data/ApiIntegrationTest.kt` | Crear y listar proyectos: JSON {"name":"Pabellón A"} (nombre recortado, descripción vacía omitida) y lista deserializada | `scripts/correr_pruebas.sh -n 1 -g integracion` | Aprobada |
| FI-04 | Integración | `test/java/com/metrik/app/data/ApiIntegrationTest.kt` | Sincronizar recorrido medido sin conexión: Verificar que el recorrido guardado localmente se envía con su trazo y metadatos de captura, y se marca sincronizado. | `scripts/correr_pruebas.sh -n 1 -g integracion` | Aprobada |
| FI-05 | Integración | `test/java/com/metrik/app/data/ApiIntegrationTest.kt` | Descarga del DXF y análisis ML: Bytes del DXF recibidos completos; probabilidad y muros corregidos deserializados | `scripts/correr_pruebas.sh -n 1 -g integracion` | Aprobada |
| FI-06 | Integración | `test/java/com/metrik/app/data/ApiIntegrationTest.kt` | Enviar lecturas de wincha: PUT con muros ordenados por índice; reporte deserializado | `scripts/correr_pruebas.sh -n 1 -g integracion` | Aprobada |
| FI-07 | Integración | `test/java/com/metrik/app/data/ApiIntegrationTest.kt` | Cambio de URL del servidor en caliente: Verificar que al cambiar la URL en Ajustes las siguientes llamadas van al nuevo servidor sin reiniciar. | `scripts/correr_pruebas.sh -n 1 -g integracion` | Aprobada |
| FI-08 | Integración | `androidTest/java/com/metrik/app/data/RoomIntegrationTest.kt` | Room guarda y recupera el recorrido sin pérdida: Verificar que trazo, GPS y metadatos de captura se guardan en SQLite y se leen idénticos. | `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.metrik.app.data.RoomIntegrationTest` | Aprobada (celular) |
| FI-09 | Integración | `androidTest/java/com/metrik/app/data/RoomIntegrationTest.kt` | Sincronización de pendientes con Room y la API: Verificar que los recorridos medidos sin conexión quedan pendientes y se envían todos al sincronizar. | `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.metrik.app.data.RoomIntegrationTest` | Aprobada (celular) |
| FI-10 | Integración | `test/java/com/metrik/app/data/ApiIntegrationTest.kt` | Abrir una medición del servidor con sus vértices: Verificar que al abrir una medición guardada en el servidor se descarga el detalle completo (la lista es un resumen sin vértices) y que una copia vacía se repara. | `scripts/correr_pruebas.sh -n 1 -g integracion` | Aprobada |
| FI-21 | Integración | `tests/integration/ApiAreasIntegrationTest.kt` | Registro: normaliza correo y nombre, y abre sesión: Verificar que el registro envía el correo en minúsculas y sin espacios, el nombre recortado, y luego inicia sesión. | `scripts/correr_pruebas.sh -n 1 -g integracion` | Aprobada |
| FI-22 | Integración | `tests/integration/ApiAreasIntegrationTest.kt` | Renombrar y eliminar proyecto: Verificar los métodos HTTP, rutas y cuerpo de renombrar (PATCH) y eliminar (DELETE, respuesta 204 sin cuerpo). | `scripts/correr_pruebas.sh -n 1 -g integracion` | Aprobada |
| FI-23 | Integración | `tests/integration/ApiAreasIntegrationTest.kt` | Listar los recorridos de un proyecto en el servidor: Verificar que la lista resumen (sin vértices) se deserializa con sus valores por defecto. | `scripts/correr_pruebas.sh -n 1 -g integracion` | Aprobada |
| FI-24 | Integración | `tests/integration/ApiAreasIntegrationTest.kt` | Terreno GPS: referencia externa omite los campos nulos: Verificar que la referencia GPS envía solo los datos reales indicados y deserializa el error medido. | `scripts/correr_pruebas.sh -n 1 -g integracion` | Aprobada |
| FI-25 | Integración | `tests/integration/ApiAreasIntegrationTest.kt` | Reporte de validación: 409 significa «aún sin medidas»: Verificar que un 409 del servidor se interpreta como 'sin reporte' y que otro error HTTP sí se propaga. | `scripts/correr_pruebas.sh -n 1 -g integracion` | Aprobada |
| FI-26 | Integración | `tests/integration/ApiAreasIntegrationTest.kt` | Calibración: se envía el tipo y los parámetros: Verificar el cuerpo de POST /calibrations. | `scripts/correr_pruebas.sh -n 1 -g integracion` | Aprobada |
| FI-27 | Integración | `tests/integration/ApiAreasIntegrationTest.kt` | Mensajes de error: sin conexión, 404, 500 y 401 sin detalle: Verificar los textos que ve el usuario ante cada tipo de fallo de red o de servidor. | `scripts/correr_pruebas.sh -n 1 -g integracion` | Aprobada |
| FI-28 | Integración | `tests/integration/ApiAreasIntegrationTest.kt` | userMessage() da el mismo texto cada vez que se llama: Verificar que mostrar el mensaje de un error no lo cambia si se pide otra vez (p. ej. al registrarlo y luego mostrarlo). | `scripts/correr_pruebas.sh -n 1 -g integracion` | Aprobada |
| FB-01 | Caja blanca | `tests/whitebox/CajaBlancaGeometriaTest.kt` | snapTurnAngle: ramas dentro y fuera de la tolerancia (límite exacto): Cubrir ambas ramas de `abs(angulo - cercano) <= tolerancia`, incluido el borde exacto. | `scripts/correr_pruebas.sh -n 1 -g caja-blanca` | Aprobada |
| FB-02 | Caja blanca | `tests/whitebox/CajaBlancaGeometriaTest.kt` | closureTolerance: piso (base), tramo proporcional y techo de 3 m: Cubrir las tres ramas de minOf(maxOf(base, 5 % del camino), maxOf(base, 3)). | `scripts/correr_pruebas.sh -n 1 -g caja-blanca` | Aprobada |
| FB-03 | Caja blanca | `tests/whitebox/CajaBlancaGeometriaTest.kt` | trimLoop: trazo corto, sin regreso al inicio y con regreso: Cubrir las tres salidas: menos de 6 puntos, punto más cercano fuera de la tolerancia, y recorte. | `scripts/correr_pruebas.sh -n 1 -g caja-blanca` | Aprobada |
| FB-04 | Caja blanca | `tests/whitebox/CajaBlancaGeometriaTest.kt` | normalize: duplicados, punto de cierre repetido y menos de 3 vértices: Cubrir las ramas de limpieza de vértices y el error por polígono degenerado. | `scripts/correr_pruebas.sh -n 1 -g caja-blanca` | Aprobada |
| FB-05 | Caja blanca | `tests/whitebox/CajaBlancaGeometriaTest.kt` | isSimple: lados cruzados, sin cruce y lados que solo se tocan: Cubrir las ramas de segmentsIntersect (cruce propio, sin cruce, contacto en un extremo) y el salto del último lado. | `scripts/correr_pruebas.sh -n 1 -g caja-blanca` | Aprobada |
| FB-06 | Caja blanca | `tests/whitebox/CajaBlancaGeometriaTest.kt` | smoothTrack: menos de 3 puntos distintos y recorrido demasiado corto: Cubrir las dos ramas de error al inicio del suavizado. | `scripts/correr_pruebas.sh -n 1 -g caja-blanca` | Aprobada |
| FL-01 | Carga | `tests/load/CargaApiTest.kt` | Carga: 2 000 consultas de proyectos con 50 en paralelo: Medir fallas y tiempo del cliente ante muchas consultas simultáneas. | `scripts/correr_pruebas.sh -n 1 -g carga` | Aprobada |
| FL-02 | Carga | `tests/load/CargaApiTest.kt` | Carga: 500 inicios de sesión simultáneos (login + /me): Medir fallas y tiempo del flujo de inicio de sesión repetido muchas veces a la vez. | `scripts/correr_pruebas.sh -n 1 -g carga` | Aprobada |
| FC-01 | Caja negra | `androidTest/java/com/metrik/app/blackbox/BlackBoxTest.kt` | Login: particiones del correo y contraseña vacía: Verificar los mensajes de la pantalla de login para cada clase de entrada. | `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.metrik.app.blackbox.BlackBoxTest` | Aprobada (celular) |
| FC-02 | Caja negra | `androidTest/java/com/metrik/app/blackbox/BlackBoxTest.kt` | Registro: valores límite de la contraseña: Verificar el límite inferior de longitud de la contraseña (8 caracteres). | `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.metrik.app.blackbox.BlackBoxTest` | Aprobada (celular) |
| FC-03 | Caja negra | `androidTest/java/com/metrik/app/blackbox/BlackBoxTest.kt` | Lecturas de wincha: entradas inválidas y límites: Verificar la validación de las lecturas de wincha antes de enviarlas. | `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.metrik.app.blackbox.BlackBoxTest` | Aprobada (celular) |
| FC-04 | Caja negra | `androidTest/java/com/metrik/app/blackbox/BlackBoxTest.kt` | Ajustes: modo de medición: Verificar que el usuario elige cómo medir y que no se muestra ninguna configuración técnica de conexión. | `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.metrik.app.blackbox.BlackBoxTest` | Aprobada (celular) |
| FC-05 | Caja negra | `androidTest/java/com/metrik/app/blackbox/BlackBoxTest.kt` | Plano: cambio de escala y distancias: Verificar que al elegir otra escala cambian las medidas en papel y que se muestran ambas distancias. | `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.metrik.app.blackbox.BlackBoxTest` | Aprobada (celular) |
| FF-01 | Funcional | `androidTest/java/com/metrik/app/functional/FlujoFuncionalTest.kt` | Inicio de sesión y creación de proyecto: Verificar el flujo de entrada: contraseña errónea → mensaje; correcta → proyectos; crear proyecto. | `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.metrik.app.functional.FlujoFuncionalTest` | Aprobada (celular) |
| FF-02 | Funcional | `androidTest/java/com/metrik/app/functional/FlujoFuncionalTest.kt` | Medir un ambiente y exportar el plano a DXF: Verificar el flujo completo de medición: recorrido con esquinas → plano suavizado → guardar → sincronizar → DXF. | `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.metrik.app.functional.FlujoFuncionalTest` | Aprobada (celular) |
| FF-03 | Funcional | `androidTest/java/com/metrik/app/functional/FlujoFuncionalTest.kt` | Análisis ML y validación con wincha: Verificar: medir → analizar con ML → registrar lecturas de wincha → ver margen de error. | `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.metrik.app.functional.FlujoFuncionalTest` | Aprobada (celular) |
| FF-04 | Funcional | `tests/functional/FlujoUsuarioTest.kt` | Flujo completo: registro → proyecto → recorrido → DXF → wincha: Recorrer el flujo principal de un usuario nuevo y verificar el orden de las llamadas y que, tras iniciar sesión, todas llevan el token. | `scripts/correr_pruebas.sh -n 1 -g funcionales` | Aprobada |
| FF-05 | Funcional | `tests/functional/FlujoUsuarioTest.kt` | Sin conexión: el recorrido queda pendiente y se envía al volver la red: Verificar el trabajo sin conexión: guardar localmente, fallar al sincronizar sin red con mensaje claro y sincronizar después. | `scripts/correr_pruebas.sh -n 1 -g funcionales` | Aprobada |
| FF-06 | Funcional | `tests/functional/FlujoUsuarioTest.kt` | Sesión caducada a mitad del flujo y cierre de sesión: Verificar que un 401 con sesión iniciada da un mensaje claro, que el recorrido local no se pierde y que cerrar sesión borra el token. | `scripts/correr_pruebas.sh -n 1 -g funcionales` | Aprobada |
| FH-01 | Humo | `tests/smoke/HumoTest.kt` | Humo: el núcleo geométrico calcula área y perímetro: Comprobar que el cálculo básico responde. | `scripts/correr_pruebas.sh -n 1 -g humo` | Aprobada |
| FH-02 | Humo | `tests/smoke/HumoTest.kt` | Humo: un recorrido simple se suaviza a un plano de 4 vértices: Comprobar que el suavizado arranca y termina sin error. | `scripts/correr_pruebas.sh -n 1 -g humo` | Aprobada |
| FH-03 | Humo | `tests/smoke/HumoTest.kt` | Humo: el cliente HTTP llega al servidor y lee la respuesta: Comprobar que la app puede hablar con la API. | `scripts/correr_pruebas.sh -n 1 -g humo` | Aprobada |
| FH-04 | Humo | `androidTest/java/com/metrik/app/smoke/HumoCelularTest.kt` | Humo: la app arranca y muestra el inicio de sesión: Comprobar que la app se abre sin cerrarse y llega a la primera pantalla. | `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.metrik.app.smoke.HumoCelularTest` | Aprobada (celular) |
| FE-01 | E2E | `androidTest/java/com/metrik/app/e2e/FlujoE2ETest.kt` | E2E: de la app al backend real (login, plano, DXF, ML y validación): Verificar el flujo completo de un usuario con la app real, el servidor FastAPI y su base de datos, sin simulaciones de red. | `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.metrik.app.e2e.FlujoE2ETest` | Aprobada (celular) |
