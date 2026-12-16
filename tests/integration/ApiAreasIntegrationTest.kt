package com.metrik.app.data

import com.metrik.app.data.remote.ApiClient
import com.metrik.app.data.remote.userMessage
import com.metrik.app.data.repository.DefaultAuthRepository
import com.metrik.app.data.repository.DefaultCalibrationRepository
import com.metrik.app.data.repository.DefaultProjectRepository
import com.metrik.app.data.repository.DefaultSurveyRepository
import com.metrik.app.data.repository.DefaultValidationRepository
import com.metrik.app.data.session.Session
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
 * Integración por área (auth, proyectos, recorridos, GPS, calibración, errores): repositorio + Retrofit + serialización
 * contra un servidor HTTP simulado. Complementa a ApiIntegrationTest (FI-01 a FI-10) sin repetir sus casos.
 */
class ApiAreasIntegrationTest {
    @get:Rule val ev = EvidenceRule()
    private lateinit var server: MockWebServer
    private lateinit var session: FakeSessionStore
    private lateinit var api: ApiClient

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

    @Test
    @Evidencia(
        id = "FI-21", nombre = "Registro: normaliza correo y nombre, y abre sesión", requisito = "RF-16",
        objetivo = "Verificar que el registro envía el correo en minúsculas y sin espacios, el nombre recortado, y luego inicia sesión.",
        entrada = "register(' ANA@MetriK.pe ', '  Ana Pérez ', clave) con respuestas simuladas de /auth/register, /auth/login y /auth/me",
        esperado = "POST /auth/register con email 'ana@metrik.pe' y full_name 'Ana Pérez'; después login y /me; sesión con token",
    )
    fun registroNormalizaYAbreSesion() = runBlocking {
        server.enqueue(json(201, usuario))
        server.enqueue(json(200, """{"access_token":"tok9","token_type":"bearer"}"""))
        server.enqueue(json(200, usuario))
        DefaultAuthRepository(api, session).register(" ANA@MetriK.pe ", "  Ana Pérez ", "clave-segura-123")
        val reg = server.takeRequest()
        val rutas = listOf(reg.url.encodedPath, server.takeRequest().url.encodedPath, server.takeRequest().url.encodedPath)
        val body = reg.body!!.utf8()
        ev.obtenido = "rutas=$rutas, body=$body, token='${session.session.value.token}'"
        assertEquals(listOf("/api/v1/auth/register", "/api/v1/auth/login", "/api/v1/auth/me"), rutas)
        assertTrue("\"email\":\"ana@metrik.pe\"" in body)
        assertTrue("\"full_name\":\"Ana Pérez\"" in body)
        assertEquals("tok9", session.session.value.token)
    }

    @Test
    @Evidencia(
        id = "FI-22", nombre = "Renombrar y eliminar proyecto", requisito = "RF-16",
        objetivo = "Verificar los métodos HTTP, rutas y cuerpo de renombrar (PATCH) y eliminar (DELETE, respuesta 204 sin cuerpo).",
        entrada = "rename(7, '  Pabellón B  ') y delete(7)", esperado = "PATCH /projects/7 con {\"name\":\"Pabellón B\"} y DELETE /projects/7",
    )
    fun renombrarYEliminarProyecto() = runBlocking {
        server.enqueue(json(200, """{"id":7,"name":"Pabellón B","description":null,"created_at":"2026-01-01T00:00:00Z"}"""))
        server.enqueue(MockResponse.Builder().code(204).build())
        val repo = DefaultProjectRepository(api)
        val renombrado = repo.rename(7, "  Pabellón B  ")
        repo.delete(7)
        val patch = server.takeRequest()
        val delete = server.takeRequest()
        ev.obtenido = "${patch.method} ${patch.url.encodedPath} ${patch.body!!.utf8()} → '${renombrado.name}'; ${delete.method} ${delete.url.encodedPath}"
        assertEquals("PATCH", patch.method)
        assertEquals("""{"name":"Pabellón B"}""", patch.body!!.utf8())
        assertEquals("DELETE", delete.method)
        assertEquals("/api/v1/projects/7", delete.url.encodedPath)
    }

    @Test
    @Evidencia(
        id = "FI-23", nombre = "Listar los recorridos de un proyecto en el servidor", requisito = "RF-17",
        objetivo = "Verificar que la lista resumen (sin vértices) se deserializa con sus valores por defecto.",
        entrada = "GET /projects/3/surveys con dos recorridos sin vértices", esperado = "2 recorridos con nombre, área y perímetro; vértices vacíos",
    )
    fun listarRecorridosRemotos() = runBlocking {
        server.enqueue(json(200, """[{"id":1,"project_id":3,"name":"Aula 1","mode":"interior","area_m2":20.0,"perimeter_m":18.0,"scale_denominator":50},
            {"id":2,"project_id":3,"name":"Patio","mode":"exterior","area_m2":120.5,"perimeter_m":44.2,"scale_denominator":200}]"""))
        val lista = DefaultSurveyRepository(api, InMemorySurveyDao()).remote(3)
        ev.obtenido = lista.joinToString(" | ") { "${it.name}: ${it.areaM2} m², ${it.perimeterM} m, vértices=${it.vertices.size}" }
        assertEquals(listOf("Aula 1", "Patio"), lista.map { it.name })
        assertEquals(120.5, lista[1].areaM2, 1e-9)
        assertTrue(lista.all { it.vertices.isEmpty() && it.closed })
    }

    @Test
    @Evidencia(
        id = "FI-24", nombre = "Terreno GPS: referencia externa omite los campos nulos", requisito = "RF-14",
        objetivo = "Verificar que la referencia GPS envía solo los datos reales indicados y deserializa el error medido.",
        entrada = "submitGpsReference(55, 'catastro', área real 410.0, perímetro real null)",
        esperado = "PUT /surveys/55/gps-reference con reference_type y real_area_m2 (sin real_perimeter_m); error de área leído",
    )
    fun referenciaGps() = runBlocking {
        server.enqueue(json(200, """{"reference_label":"Catastro","measured_area_m2":401.8,"real_area_m2":410.0,"area_error_pct":2.0,"measured_perimeter_m":82.1,"target_pct":5.0,"meets_target":true}"""))
        val r = DefaultValidationRepository(api).submitGpsReference(55, "catastro", 410.0, null)
        val req = server.takeRequest()
        val body = req.body!!.utf8()
        ev.obtenido = "${req.method} ${req.url.encodedPath} $body → error de área ${r.areaErrorPct}%, cumple=${r.meetsTarget}"
        assertEquals("PUT", req.method)
        assertEquals("/api/v1/surveys/55/gps-reference", req.url.encodedPath)
        assertTrue("\"real_area_m2\":410.0" in body)
        assertTrue("real_perimeter_m" !in body)
        assertEquals(2.0, r.areaErrorPct!!, 1e-9)
    }

    @Test
    @Evidencia(
        id = "FI-25", nombre = "Reporte de validación: 409 significa «aún sin medidas»", requisito = "RF-13",
        objetivo = "Verificar que un 409 del servidor se interpreta como 'sin reporte' y que otro error HTTP sí se propaga.",
        entrada = "GET /surveys/55/validation → 409, luego → 500", esperado = "primer get() = null; segundo lanza HttpException 500",
    )
    fun validacionSinMedidas() = runBlocking {
        server.enqueue(json(409, """{"detail":"Sin medidas con wincha"}"""))
        server.enqueue(json(500, """{"detail":"fallo interno"}"""))
        val repo = DefaultValidationRepository(api)
        val sinReporte = repo.get(55)
        val error = runCatching { repo.get(55) }.exceptionOrNull()
        val mensaje = error?.userMessage() // una sola vez: ver FI-28
        ev.obtenido = "409 → $sinReporte; 500 → ${error?.javaClass?.simpleName}: '$mensaje'"
        assertNull(sinReporte)
        assertEquals("fallo interno", mensaje)
    }

    @Test
    @Evidencia(
        id = "FI-26", nombre = "Calibración: se envía el tipo y los parámetros", requisito = "RF-05",
        objetivo = "Verificar el cuerpo de POST /calibrations.", entrada = "save('step_length', {longitud_paso_m: 0.72})",
        esperado = "POST /calibrations con kind 'step_length' y params con longitud_paso_m 0.72",
    )
    fun calibracion() = runBlocking {
        server.enqueue(json(201, """{"id":1}"""))
        DefaultCalibrationRepository(api).save("step_length", mapOf("longitud_paso_m" to 0.72))
        val req = server.takeRequest()
        val body = req.body!!.utf8()
        ev.obtenido = "${req.method} ${req.url.encodedPath} $body"
        assertEquals("/api/v1/calibrations", req.url.encodedPath)
        assertTrue("\"kind\":\"step_length\"" in body)
        assertTrue("\"longitud_paso_m\":0.72" in body)
    }

    @Test
    @Evidencia(
        id = "FI-27", nombre = "Mensajes de error: sin conexión, 404, 500 y 401 sin detalle", requisito = "RNF-09",
        objetivo = "Verificar los textos que ve el usuario ante cada tipo de fallo de red o de servidor.",
        entrada = "Servidor apagado; 404; 500 sin detail; 401 sin detail",
        esperado = "'Sin conexión…', 'No encontrado', 'Error del servidor (500)', 'Sesión no válida…'",
    )
    fun mensajesDeError() = runBlocking {
        server.enqueue(json(404, """{"detail":"x"}"""))
        server.enqueue(json(500, "{}"))
        server.enqueue(json(401, "{}"))
        val m404 = runCatching { api.api().projects() }.exceptionOrNull()!!.userMessage()
        val m500 = runCatching { api.api().projects() }.exceptionOrNull()!!.userMessage()
        val m401 = runCatching { api.api().projects() }.exceptionOrNull()!!.userMessage()
        server.close()
        val sinRed = runCatching { api.api().projects() }.exceptionOrNull()!!.userMessage()
        ev.obtenido = "404 → '$m404' | 500 → '$m500' | 401 → '$m401' | sin red → '$sinRed'"
        assertEquals("No encontrado", m404)
        assertEquals("Error del servidor (500)", m500)
        assertTrue(m401.startsWith("Sesión no válida"))
        assertTrue(sinRed.startsWith("Sin conexión con el servidor"))
    }

    @Test
    @Evidencia(
        id = "FI-28", nombre = "userMessage() da el mismo texto cada vez que se llama", requisito = "RNF-09",
        objetivo = "Verificar que mostrar el mensaje de un error no lo cambia si se pide otra vez (p. ej. al registrarlo y luego mostrarlo).",
        entrada = "Un 422 con detail 'Altura fuera de rango'; userMessage() llamado dos veces sobre la misma excepción",
        esperado = "Las dos llamadas devuelven 'Altura fuera de rango'",
    )
    fun userMessageEsRepetible() = runBlocking {
        server.enqueue(json(422, """{"detail":"Altura fuera de rango"}"""))
        val error = runCatching { api.api().projects() }.exceptionOrNull()!!
        val primera = error.userMessage()
        val segunda = error.userMessage()
        ev.obtenido = "1.ª llamada='$primera'; 2.ª llamada='$segunda'"
        assertEquals(primera, segunda)
    }
}
