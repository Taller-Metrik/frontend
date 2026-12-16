# Pruebas de caja negra

Derivado del código de `app/src/androidTest/java/com/metrik/app/blackbox/BlackBoxTest.kt` (5 pruebas, FC-01 a FC-05).
Cada pantalla se prueba **solo con entradas y salidas visibles**, sin usar su implementación.
Ejecutadas el 2026-12-16 en el celular indicado abajo (5 de 5 aprobadas). Logs y reporte: `evidencias/frontend/android-test/`.

**Hardware y software (común a todas):**

| Elemento | Valor |
|---|---|
| Hardware usado | **HONOR ABR-LX3** (serie AQFS6R5225001988). *No es el Samsung Galaxy A25 5G (SM-A256E) de referencia del proyecto; repetir allí si se exige ese equipo.* |
| Sistema operativo | Android 15 (SDK 35) |
| Software | App MetriK (`com.metrik.app`, build debug), Jetpack Compose UI Test, AndroidJUnit4, `./gradlew :app:connectedDebugAndroidTest` |
| Datos externos | Ninguno: repositorios falsos en memoria dentro de la prueba; sin red ni servidor |
| Ejecutar | `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.metrik.app.blackbox.BlackBoxTest` |

---

## FC-01 · Login: particiones del correo y contraseña vacía (RF-16)

- **Escenario:** el usuario intenta iniciar sesión con distintos correos y sin contraseña.
- **Datos de entrada:** correo vacío · `ana@` · `ana@metrik` · `ana@metrik.pe` con contraseña vacía.
- **Entorno:** pantalla `LoginScreen` con `AuthViewModel` y un repositorio de autenticación falso que cuenta las llamadas.
- **Parámetros:** campos `auth_email`, `login_submit`; correo y contraseña vacíos al inicio.
- **Condiciones iniciales:**
  1. App MetriK debug instalada en el celular.
  2. Pantalla de login mostrada, sin sesión iniciada.
  3. Campos de correo y contraseña vacíos.
  4. Repositorio de autenticación falso con 0 llamadas.
- **Resultados esperados:** «Ingresa tu correo» · «Correo no válido» · «Correo no válido» · «Ingresa tu contraseña»; 0 llamadas al servidor.
- **Método de prueba:** partición de equivalencia (correo vacío / sin dominio / dominio sin punto / válido).
- **Hardware y software:** ver tabla común.

| Clase | Entrada | Esperado | Resultado obtenido en el celular |
|---|---|---|---|
| Vacío | `` | Ingresa tu correo | Cumple (aprobada en el celular) |
| Inválida 1 | `ana@` | Correo no válido | Cumple (aprobada en el celular) |
| Inválida 2 | `ana@metrik` | Correo no válido | Cumple (aprobada en el celular) |
| Válido + contraseña vacía | `ana@metrik.pe` | Ingresa tu contraseña | Cumple (aprobada en el celular) |
| Llamadas al servidor | — | 0 | Cumple (aprobada en el celular) |

**Resultado real (FC-01):** APROBADO. Obtenido: mensajes correctos para: [vacío, ana@, ana@metrik, válido sin contraseña]; llamadas al servidor=0.


## FC-02 · Registro: valores límite de la contraseña (RF-16, RNF-07)

- **Escenario:** una persona se registra con una contraseña en el límite inferior de longitud.
- **Datos de entrada:** nombre `Ana Medidora`, correo `ana@metrik.pe`, contraseña de 7 caracteres (`1234567`) y luego de 8 (`12345678`).
- **Entorno:** pantalla `RegisterScreen` con `AuthViewModel` y repositorio de autenticación falso.
- **Parámetros:** longitud mínima de contraseña = 8.
- **Condiciones iniciales:**
  1. App MetriK debug instalada.
  2. Pantalla de registro mostrada, sin sesión.
  3. Nombre y correo válidos ya escritos.
  4. Repositorio falso con 0 llamadas.
- **Resultados esperados:** con 7 → «Mínimo 8 caracteres» y 0 llamadas; con 8 → registro aceptado.
- **Método de prueba:** análisis de valores límite (7 = justo debajo, 8 = límite).
- **Hardware y software:** ver tabla común.

| Valor | Entrada | Esperado | Resultado obtenido en el celular |
|---|---|---|---|
| Debajo del límite | 7 caracteres | Mínimo 8 caracteres; no registra | Cumple (aprobada en el celular) |
| En el límite | 8 caracteres | Registro aceptado | Cumple (aprobada en el celular) |

**Resultado real (FC-02):** APROBADO. Obtenido: 7 caracteres → error, llamadas=0; 8 caracteres → registrado=true.


## FC-03 · Lecturas de wincha: entradas inválidas y límites (RF-13)

- **Escenario:** el usuario valida su medición ingresando lecturas de wincha de cada muro.
- **Datos de entrada:** muro 1 `abc`, muro 2 `0`, muro 3 `200.01`; luego `5`, `4,00`, `5`, `4` m.
- **Entorno:** pantalla `ValidationScreen` con `ValidationViewModel`, un levantamiento «Aula 201» de 5 × 4 m y un repositorio de validación falso que devuelve un reporte que cumple el objetivo (≤ 3 %).
- **Parámetros:** rango válido de lectura: mayor que 0 y hasta 200 m; objetivo de error ≤ 3 %.
- **Condiciones iniciales:**
  1. App MetriK debug instalada.
  2. Existe un levantamiento «Aula 201» con 4 muros.
  3. Pantalla de validación abierta, campos de lectura vacíos.
- **Resultados esperados:** «No es un número», «Debe ser mayor que 0», «Máximo 200 m»; con datos válidos, veredicto «Cumple el objetivo (≤ 3 %)».
- **Método de prueba:** partición de equivalencia (no numérico / ≤ 0 / > 200 / válido) y valores límite (0 y 200.01).
- **Hardware y software:** ver tabla común.

| Clase | Entrada | Esperado | Resultado obtenido en el celular |
|---|---|---|---|
| No numérico | `abc` | No es un número | Cumple (aprobada en el celular) |
| Límite inferior inválido | `0` | Debe ser mayor que 0 | Cumple (aprobada en el celular) |
| Límite superior inválido | `200.01` | Máximo 200 m | Cumple (aprobada en el celular) |
| Válidas | 5 / 4,00 / 5 / 4 | Cumple el objetivo (≤ 3 %) | Cumple (aprobada en el celular) |

**Resultado real (FC-03):** APROBADO. Obtenido: 3 errores mostrados; con datos válidos → 'Cumple el objetivo (≤ 3 %)'.


## FC-04 · Ajustes: modo de medición (RNF-06)

- **Escenario:** el usuario elige cómo medir (pasos o cámara ARCore).
- **Datos de entrada:** tocar «Pasos» y luego «Cámara (ARCore)».
- **Entorno:** pantalla `SettingsScreen` con almacén de sesión en memoria y ARCore forzado como soportado.
- **Parámetros:** modos `steps` y `arcore`.
- **Condiciones iniciales:**
  1. App MetriK debug instalada.
  2. Pantalla de Ajustes abierta.
  3. ARCore simulado como soportado (no depende del celular).
  4. Sesión en memoria con modo inicial por defecto.
- **Resultados esperados:** se guarda la opción elegida en cada toque; no existe campo de URL del servidor.
- **Método de prueba:** tabla de decisiones (opción elegida → modo guardado) más comprobación de ausencia de campo técnico.
- **Hardware y software:** ver tabla común.

| Acción | Esperado | Resultado obtenido en el celular |
|---|---|---|
| Tocar «Pasos» | modo guardado = `steps` | Cumple (aprobada en el celular) |
| Tocar «Cámara (ARCore)» | modo guardado = `arcore` | Cumple (aprobada en el celular) |
| Buscar campo de URL | no existe | Cumple (aprobada en el celular) |

**Resultado real (FC-04):** APROBADO. Obtenido: modo guardado=arcore; sin campo de URL=true.


## FC-05 · Plano: cambio de escala y distancias (RF-07, RF-10)

- **Escenario:** el usuario cambia la escala del plano y consulta distancias entre vértices.
- **Datos de entrada:** aula de 5 × 4 m; escala 1:50 → 1:100; vértices V1 y V3.
- **Entorno:** pantalla `PlanScreen` con `PlanViewModel` y un repositorio de plano falso (sin DXF ni ML).
- **Parámetros:** escalas 1:50 y 1:100; distancias Euclidiana y Manhattan.
- **Condiciones iniciales:**
  1. App MetriK debug instalada.
  2. Levantamiento «Aula 201» (5 × 4 m, área 20 m², perímetro 18 m) cargado.
  3. Pantalla de plano abierta con escala inicial 1:50.
- **Resultados esperados:** muro 1: 100.0 mm → 50.0 mm al pasar a 1:100; Euclidiana 6.40 m y Manhattan 9.00 m.
- **Método de prueba:** partición de equivalencia por escala (1:50, 1:100) con resultado calculable a mano (5 m / 50 = 100 mm; 5 m / 100 = 50 mm; √(5²+4²) = 6,40; 5+4 = 9).
- **Hardware y software:** ver tabla común.

| Escala / consulta | Esperado | Resultado obtenido en el celular |
|---|---|---|
| 1:50, muro 1 | 100.0 mm | Cumple (aprobada en el celular) |
| 1:100, muro 1 | 50.0 mm | Cumple (aprobada en el celular) |
| Distancia Euclidiana V1–V3 | 6.40 m | Cumple (aprobada en el celular) |
| Distancia Manhattan V1–V3 | 9.00 m | Cumple (aprobada en el celular) |

**Resultado real (FC-05):** APROBADO. Obtenido: 1:50 → 100.0 mm; 1:100 → 50.0 mm; Euclidiana 6.40 m; Manhattan 9.00 m.

