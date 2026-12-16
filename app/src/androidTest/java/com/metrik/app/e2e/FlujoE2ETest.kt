package com.metrik.app.e2e

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.printToString
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.metrik.app.MainActivity
import com.metrik.app.MetrikApp
import com.metrik.app.testing.DeviceEvidenceRule
import com.metrik.app.testing.DxfGuardado
import com.metrik.app.testing.Evidencia
import com.metrik.app.testing.SimulatedOdometrySource
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import java.net.HttpURLConnection
import java.net.URL

/**
 * Prueba End-to-End: la app real en el celular habla con el backend REAL (FastAPI + base de datos), sin MockWebServer.
 * El backend corre en la PC y el celular lo alcanza por `adb reverse tcp:8000 tcp:8000` (http://127.0.0.1:8000).
 * Solo el odómetro se inyecta (ARCore exige mover el celular); todo lo demás —login, proyecto, plano, DXF, ML y
 * validación— pasa por la API de verdad, y al final se consulta el backend para comprobar lo que quedó guardado.
 *
 * Preparación (ver docs/PRUEBAS.md): backend en 127.0.0.1:8000 y `adb reverse tcp:8000 tcp:8000`.
 */
@RunWith(AndroidJUnit4::class)
class FlujoE2ETest {
    private val compose = createEmptyComposeRule()
    private val ev = DeviceEvidenceRule()
    @get:Rule val chain: RuleChain = RuleChain.outerRule(compose).around(ev)

    private val base = "http://127.0.0.1:8000/api/v1"
    private val email = "e2e-app@metrik.pe"
    private val password = "clave-segura-123"
    private val proyecto = "E2E ${System.currentTimeMillis() % 100000}"
    private var scenario: ActivityScenario<MainActivity>? = null

    private fun http(method: String, path: String, body: String? = null, token: String? = null, form: Boolean = false): Pair<Int, String> {
        val c = URL(base + path).openConnection() as HttpURLConnection
        c.requestMethod = method
        c.connectTimeout = 5_000; c.readTimeout = 20_000
        if (token != null) c.setRequestProperty("Authorization", "Bearer $token")
        if (body != null) {
            c.doOutput = true
            c.setRequestProperty("Content-Type", if (form) "application/x-www-form-urlencoded" else "application/json")
            c.outputStream.use { it.write(body.toByteArray()) }
        }
        val code = c.responseCode
        val text = (if (code < 400) c.inputStream else c.errorStream)?.bufferedReader()?.use { it.readText() }.orEmpty()
        return code to text
    }

    @Before
    fun setUp() {
        // El backend debe estar encendido: si no, la prueba falla aquí con un mensaje claro (no se simula nada).
        val (code, _) = http("POST", "/auth/register", """{"email":"$email","full_name":"Ana E2E","password":"$password"}""")
        assertTrue("backend no disponible o registro rechazado (HTTP $code)", code == 201 || code == 200 || code == 400 || code == 409)
        val container = ApplicationProvider.getApplicationContext<MetrikApp>().container
        runBlocking {
            container.session.logout()
            container.session.setBaseUrl("$base/")
            container.session.setOdometryMode("auto")
        }
        container.database.clearAllTables()
        container.odometryOverride = SimulatedOdometrySource()
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    @After
    fun tearDown() { scenario?.close() }

    private fun waitTag(tag: String, ms: Long = 15_000) {
        try {
            compose.waitUntil(ms) { compose.onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty() }
        } catch (e: androidx.compose.ui.test.ComposeTimeoutException) {
            val textos = Regex("Text = '[^']*'").findAll(compose.onRoot().printToString(60)).map { it.value }.toList()
            throw AssertionError("No apareció '$tag'. Textos en pantalla: $textos", e)
        }
    }

    @Test
    @Evidencia(
        id = "FE-01", nombre = "E2E: de la app al backend real (login, plano, DXF, ML y validación)", requisito = "CU-01, CU-02, CU-04, CU-06",
        objetivo = "Verificar el flujo completo de un usuario con la app real, el servidor FastAPI y su base de datos, sin simulaciones de red.",
        precondiciones = "Backend en la PC (127.0.0.1:8000) alcanzado con adb reverse; usuario e2e-app@metrik.pe; odómetro simulado (aula 5 × 4 m)",
        entrada = "Login real, proyecto nuevo, recorrido de 4 esquinas, guardar, exportar DXF, analizar ML, lecturas de wincha 5 / 4 / 5 / 4 m",
        esperado = "Cada paso responde del backend real; el proyecto y el recorrido (4 vértices) quedan guardados en el servidor",
    )
    fun flujoCompletoContraBackendReal() {
        compose.onNodeWithTag("auth_email").performTextClearance()
        compose.onNodeWithTag("auth_email").performTextInput(email)
        compose.onNodeWithTag("auth_password").performTextClearance()
        compose.onNodeWithTag("auth_password").performTextInput(password)
        compose.onNodeWithTag("login_submit").performClick()

        waitTag("new_project")
        compose.onNodeWithTag("new_project").performClick()
        compose.onNodeWithTag("project_name").performTextInput(proyecto)
        compose.onNodeWithTag("project_create").performClick()
        waitTag("project_$proyecto")
        compose.onNodeWithTag("project_$proyecto").performClick()

        compose.onNodeWithTag("measure_interior").performClick()
        compose.onNodeWithTag("measure_start").performClick()
        listOf(5_100L, 4_000L, 5_000L, 4_200L).forEach { wait ->
            Thread.sleep(wait)
            compose.onNodeWithTag("measure_corner").performClick()
        }
        compose.onNodeWithTag("measure_finish").performClick()
        compose.onNodeWithTag("survey_name").performScrollTo().performTextInput("Aula E2E")
        compose.onNodeWithTag("survey_save").performScrollTo().performClick()

        waitTag("plan_export_dxf")
        DxfGuardado.limpiar("metrik_aula_e2e_1-")
        compose.onNodeWithTag("plan_export_dxf").performScrollTo().performClick()
        // La app abre el selector «Abrir o enviar» al guardar: se comprueba el archivo y se cierra el selector.
        assertTrue("El DXF no se guardó en Descargas/MetriK", DxfGuardado.esperarYCerrarSelector("metrik_aula_e2e_1-"))

        // El botón queda deshabilitado mientras la pantalla está ocupada: se espera a que se habilite.
        compose.waitUntil(15_000) { compose.onAllNodes(hasTestTag("plan_ml") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
        // Con el backend real la pantalla puede seguir ocupada un instante tras el DXF: se reintenta el toque.
        var intentos = 0
        while (compose.onAllNodes(hasTestTag("ml_probability")).fetchSemanticsNodes().isEmpty() && intentos < 4) {
            intentos++
            compose.onNodeWithTag("plan_ml").performScrollTo().performClick()
            runCatching { compose.waitUntil(8_000) { compose.onAllNodes(hasTestTag("ml_probability")).fetchSemanticsNodes().isNotEmpty() } }
        }
        waitTag("ml_probability", 5_000)

        compose.onNodeWithTag("plan_validate").performScrollTo().performClick()
        waitTag("reading_0_1")
        listOf("5", "4", "5", "4").forEachIndexed { i, v ->
            compose.onNodeWithTag("reading_${i}_1").performScrollTo().performTextInput(v)
        }
        compose.onNodeWithTag("validation_submit").performScrollTo().performClick()
        waitTag("validation_verdict", 20_000)
        compose.onNodeWithTag("validation_verdict").performScrollTo().assertIsDisplayed()

        // Comprobación en el servidor real: el proyecto y el recorrido existen allí.
        val (_, tokenJson) = http("POST", "/auth/login", "username=$email&password=$password", form = true)
        val token = JSONObject(tokenJson).getString("access_token")
        val projects = JSONArray(http("GET", "/projects", token = token).second)
        var pid = -1
        for (i in 0 until projects.length()) if (projects.getJSONObject(i).getString("name") == proyecto) pid = projects.getJSONObject(i).getInt("id")
        assertTrue("el proyecto '$proyecto' no está en el servidor", pid > 0)
        val surveys = JSONArray(http("GET", "/projects/$pid/surveys", token = token).second)
        assertTrue("el recorrido no llegó al servidor", surveys.length() == 1)
        ev.obtenido = "login, proyecto '$proyecto' (#$pid), recorrido sincronizado, DXF guardado, ML y validación mostrados; " +
            "en el servidor: ${surveys.length()} recorrido '${surveys.getJSONObject(0).getString("name")}'"
        ev.capture()
    }
}
