package com.metrik.app.smoke

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.metrik.app.MainActivity
import com.metrik.app.MetrikApp
import com.metrik.app.testing.DeviceEvidenceRule
import com.metrik.app.testing.Evidencia
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

/** Prueba de humo en el celular: la app instalada arranca y muestra la pantalla de inicio de sesión. */
@RunWith(AndroidJUnit4::class)
class HumoCelularTest {
    private val compose = createEmptyComposeRule()
    private val ev = DeviceEvidenceRule()
    @get:Rule val chain: RuleChain = RuleChain.outerRule(compose).around(ev)
    private var scenario: ActivityScenario<MainActivity>? = null

    @Before
    fun setUp() {
        val container = ApplicationProvider.getApplicationContext<MetrikApp>().container
        runBlocking { container.session.logout() }
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    @After fun tearDown() { scenario?.close() }

    @Test
    @Evidencia(
        id = "FH-04", nombre = "Humo: la app arranca y muestra el inicio de sesión", requisito = "CU-01",
        objetivo = "Comprobar que la app se abre sin cerrarse y llega a la primera pantalla.",
        precondiciones = "App instalada, sin sesión", entrada = "Abrir la app", esperado = "Campos de correo y contraseña y botón de entrar visibles",
    )
    fun arranca() {
        compose.waitUntil(10_000) { compose.onAllNodes(hasTestTag("login_submit")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("auth_email").assertIsDisplayed()
        compose.onNodeWithTag("auth_password").assertIsDisplayed()
        compose.onNodeWithTag("login_submit").assertIsDisplayed()
        ev.obtenido = "pantalla de inicio de sesión visible (correo, contraseña y botón)"
        ev.capture()
    }
}
