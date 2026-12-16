package com.metrik.app.functional

import com.metrik.app.core.geometry.Point
import com.metrik.app.data.remote.ApiClient
import com.metrik.app.data.remote.userMessage
import com.metrik.app.data.repository.DefaultAuthRepository
import com.metrik.app.data.repository.DefaultPlanRepository
import com.metrik.app.data.repository.DefaultProjectRepository
import com.metrik.app.data.repository.DefaultSurveyRepository
import com.metrik.app.data.repository.DefaultValidationRepository
import com.metrik.app.data.session.Session
import com.metrik.app.domain.CaptureInfo
import com.metrik.app.domain.LocalSurvey
import com.metrik.app.domain.SurveyMode
import com.metrik.app.testing.EvidenceRule
import com.metrik.app.testing.Evidencia
import com.metrik.app.testing.FakeSessionStore
import com.metrik.app.testing.InMemorySurveyDao
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Flujos completos de usuario, de punta a punta en la capa de datos (sin pantalla): encadenan varios repositorios
 * contra un servidor simulado y comprueban la secuencia de peticiones y el estado local resultante.
 */
class FlujoUsuarioTest {
    @get:Rule val ev = EvidenceRule()
    private lateinit var server: MockWebServer
    private lateinit var session: FakeSessionStore
    private lateinit var api: ApiClient
    private val dao = InMemorySurveyDao()

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        session = FakeSessionStore(Session(baseUrl = server.url("/api/v1/").toString()))
        api = ApiClient({ session.session.value.baseUrl }, { session.session.value.token })
    }

    @After fun tearDown() = runCatching { server.close() }.let { }

    private fun json(code: Int, body: String) =
        MockResponse.Builder().code(code).addHeader("Content-Type", "application/json").body(body).build()

    private val usuario = """{"id":1,"email":"ana@metrik.pe","full_name":"Ana","is_active":true,"created_at":"2026-01-01T00:00:00Z"}"""
    private val plano = """{"id":55,"project_id":3,"name":"Aula","mode":"interior","area_m2":20.0,"perimeter_m":18.0,"scale_denominator":50,
        "vertices":[[0,0],[5,0],[5,4],[0,4]],"closed":true,"created_at":"2026-01-01T00:00:00Z"}"""

    private fun recorrido() = LocalSurvey(
        projectId = 3, name = "Aula", mode = SurveyMode.INTERIOR,
        points = listOf(Point(0.0, 0.0), Point(5.0, 0.0), Point(5.0, 4.0), Point(0.0, 4.0)),
        capture = CaptureInfo("arcore", 0.0, 20.0),
        vertices = listOf(Point(0.0, 0.0), Point(5.0, 0.0), Point(5.0, 4.0), Point(0.0, 4.0)),
        areaM2 = 20.0, perimeterM = 18.0, scaleDenominator = 50,
    )

    @Test
    @Evidencia(
        id = "FF-04", nombre = "Flujo completo: registro → proyecto → recorrido → DXF → wincha", requisito = "CU-01 a CU-05",
        objetivo = "Recorrer el flujo principal de un usuario nuevo y verificar el orden de las llamadas y que, tras iniciar sesión, todas llevan el token.",
        entrada = "Usuario nuevo registra cuenta, crea proyecto, guarda y sincroniza un recorrido, descarga el DXF y envía lecturas de wincha",
        esperado = "8 llamadas en orden; solo las posteriores al login llevan 'Bearer'; recorrido sincronizado (0 pendientes)",
    )
    fun flujoPrincipal() = runBlocking {
        server.enqueue(json(201, usuario))
        server.enqueue(json(200, """{"access_token":"tokF","token_type":"bearer"}"""))
        server.enqueue(json(200, usuario))
        server.enqueue(json(201, """{"id":3,"name":"Laboratorio","description":null,"created_at":"2026-01-01T00:00:00Z"}"""))
        server.enqueue(json(201, plano))
        server.enqueue(MockResponse.Builder().code(200).addHeader("Content-Type", "application/dxf").body("0\nEOF\n").build())
        server.enqueue(json(200, """{"survey_id":55,"survey_name":"Aula","report":{"n":4,"mae_m":0.02,"rmse_m":0.03,"bias_m":0.0,"std_m":0.01,"mean_rel_error_pct":0.4,"max_abs_error_m":0.03,"max_rel_error_pct":0.6,"area_error_pct":1.0,"meets_target":true,"target_pct":3.0,"walls":[]},"warnings":[]}"""))
        server.enqueue(json(200, plano))

        DefaultAuthRepository(api, session).register("ana@metrik.pe", "Ana", "clave-segura-123")
        val proyecto = DefaultProjectRepository(api).create("Laboratorio", null)
        val surveys = DefaultSurveyRepository(api, dao)
        val sync = surveys.sync(surveys.saveLocal(recorrido().copy(projectId = proyecto.id)))
        val dxf = DefaultPlanRepository(api).exportDxf(sync.remoteId!!, 50)
        val validacion = DefaultValidationRepository(api).submit(sync.remoteId!!, mapOf(0 to listOf(5.0), 1 to listOf(4.0)), 20.0)

        val peticiones = List(7) { server.takeRequest() }
        val rutas = peticiones.map { "${it.method} ${it.url.encodedPath.removePrefix("/api/v1")}" }
        val conToken = peticiones.map { it.headers["Authorization"] != null }
        ev.obtenido = "rutas=$rutas; con token=$conToken; pendientes=${dao.pending().size}; DXF=${dxf.size} bytes; cumple wincha=${validacion.report.meetsTarget}"
        assertEquals(
            listOf("POST /auth/register", "POST /auth/login", "GET /auth/me", "POST /projects", "POST /projects/3/surveys", "GET /surveys/55/export/dxf", "PUT /surveys/55/references"),
            rutas,
        )
        // register y login se hacen sin token; /me y todo lo demás llevan el token
        assertEquals(listOf(false, false, true, true, true, true, true), conToken)
        assertEquals(0, dao.pending().size)
        assertTrue(validacion.report.meetsTarget)
    }

    @Test
    @Evidencia(
        id = "FF-05", nombre = "Sin conexión: el recorrido queda pendiente y se envía al volver la red", requisito = "RF-17",
        objetivo = "Verificar el trabajo sin conexión: guardar localmente, fallar al sincronizar sin red con mensaje claro y sincronizar después.",
        entrada = "saveLocal; sync con el servidor caído; servidor nuevo en la misma URL; syncPending()",
        esperado = "1 pendiente tras el fallo con mensaje 'Sin conexión…'; syncPending envía 1; 0 pendientes y remoteId asignado",
    )
    fun sinConexionYReintento() = runBlocking {
        val repo = DefaultSurveyRepository(api, dao)
        val id = repo.saveLocal(recorrido())
        val url = server.url("/api/v1/").toString()
        server.close() // sin red
        val fallo = runCatching { repo.sync(id) }.exceptionOrNull()
        val pendientesSinRed = dao.pending().size
        val volvio = MockWebServer().apply { start(server.port) }
        try {
            session.setBaseUrl(url)
            volvio.enqueue(json(201, plano))
            val enviados = repo.syncPending()
            ev.obtenido = "fallo='${fallo?.userMessage()}'; pendientes sin red=$pendientesSinRed; reenviados=$enviados; " +
                "pendientes ahora=${dao.pending().size}; remoteId=${repo.getLocal(id)?.remoteId}"
            assertTrue(fallo!!.userMessage().startsWith("Sin conexión"))
            assertEquals(1, pendientesSinRed)
            assertEquals(1, enviados)
            assertEquals(0, dao.pending().size)
            assertEquals(55, repo.getLocal(id)?.remoteId)
        } finally {
            volvio.close()
        }
    }

    @Test
    @Evidencia(
        id = "FF-06", nombre = "Sesión caducada a mitad del flujo y cierre de sesión", requisito = "RF-16",
        objetivo = "Verificar que un 401 con sesión iniciada da un mensaje claro, que el recorrido local no se pierde y que cerrar sesión borra el token.",
        entrada = "Login correcto; saveLocal; sync → 401; logout()", esperado = "Mensaje de sesión no válida; recorrido sigue pendiente; token nulo tras logout",
    )
    fun sesionCaducada() = runBlocking {
        server.enqueue(json(200, """{"access_token":"tokViejo","token_type":"bearer"}"""))
        server.enqueue(json(200, usuario))
        server.enqueue(json(401, """{"detail":"Token expirado"}"""))
        val auth = DefaultAuthRepository(api, session)
        auth.login("ana@metrik.pe", "clave-segura-123")
        val repo = DefaultSurveyRepository(api, dao)
        val id = repo.saveLocal(recorrido())
        val fallo = runCatching { repo.sync(id) }.exceptionOrNull()
        val pendiente = dao.pending().size
        auth.logout()
        val mensaje = fallo?.userMessage() // una sola vez: ver FI-28
        ev.obtenido = "mensaje='$mensaje'; pendientes=$pendiente; token tras logout=${session.session.value.token}"
        assertEquals("Token expirado", mensaje)
        assertEquals(1, pendiente)
        assertNull(session.session.value.token)
    }
}
