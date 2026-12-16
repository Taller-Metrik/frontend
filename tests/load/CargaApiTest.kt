package com.metrik.app.load

import com.metrik.app.data.remote.ApiClient
import com.metrik.app.data.repository.DefaultAuthRepository
import com.metrik.app.data.session.Session
import com.metrik.app.testing.EvidenceRule
import com.metrik.app.testing.Evidencia
import com.metrik.app.testing.FakeSessionStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger
import kotlin.system.measureTimeMillis

/**
 * Pruebas de carga del CLIENTE: la capa de datos de la app (Retrofit + repositorios) ante muchas llamadas
 * simultáneas contra un servidor simulado local. Mide cuántas fallan y cuánto tardan; NO mide al backend real
 * (eso es la prueba de carga del backend). Los números cambian con la máquina: se reportan tal cual salen.
 */
class CargaApiTest {
    @get:Rule val ev = EvidenceRule()

    private fun json(code: Int, body: String) =
        MockResponse.Builder().code(code).addHeader("Content-Type", "application/json").body(body).build()

    private val usuario = """{"id":1,"email":"ana@metrik.pe","full_name":"Ana","is_active":true,"created_at":"2026-01-01T00:00:00Z"}"""

    private fun servidor(): MockWebServer = MockWebServer().apply {
        dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when (request.url.encodedPath) {
                "/api/v1/auth/login" -> json(200, """{"access_token":"tok","token_type":"bearer"}""")
                "/api/v1/auth/me" -> json(200, usuario)
                "/api/v1/projects" -> json(200, "[]")
                else -> json(404, """{"detail":"x"}""")
            }
        }
        start()
    }

    private fun nuevoCliente(server: MockWebServer): Pair<ApiClient, FakeSessionStore> {
        val session = FakeSessionStore(Session(baseUrl = server.url("/api/v1/").toString()))
        return ApiClient({ session.session.value.baseUrl }, { session.session.value.token }) to session
    }

    @Test
    @Evidencia(
        id = "FL-01", nombre = "Carga: 2 000 consultas de proyectos con 50 en paralelo", requisito = "RNF-01",
        objetivo = "Medir fallas y tiempo del cliente ante muchas consultas simultáneas.",
        entrada = "2 000 × GET /projects, 50 corrutinas en paralelo, servidor simulado local",
        esperado = "0 fallas; se registra el tiempo total y el rendimiento (consultas/s)",
    )
    fun consultasEnParalelo() = runBlocking {
        val server = servidor()
        try {
            val (api, _) = nuevoCliente(server)
            val fallas = AtomicInteger()
            val total = 2_000
            val ms = measureTimeMillis {
                (0 until 50).map {
                    async(Dispatchers.IO) { repeat(total / 50) { runCatching { api.api().projects() }.onFailure { fallas.incrementAndGet() } } }
                }.awaitAll()
            }
            ev.obtenido = "$total consultas, ${fallas.get()} fallaron, ${server.requestCount} recibidas por el servidor, $ms ms (${total * 1000L / maxOf(ms, 1)} consultas/s)"
            assertEquals(0, fallas.get())
            assertEquals(total, server.requestCount)
        } finally {
            server.close()
        }
    }

    @Test
    @Evidencia(
        id = "FL-02", nombre = "Carga: 500 inicios de sesión simultáneos (login + /me)", requisito = "RNF-01",
        objetivo = "Medir fallas y tiempo del flujo de inicio de sesión repetido muchas veces a la vez.",
        entrada = "500 × login (POST /auth/login + GET /auth/me), 50 en paralelo, una sesión por cliente",
        esperado = "0 fallas y 1 000 peticiones recibidas; se registra tiempo y rendimiento",
    )
    fun iniciosDeSesion() = runBlocking {
        val server = servidor()
        try {
            val fallas = AtomicInteger()
            val total = 500
            val ms = measureTimeMillis {
                (0 until 50).map {
                    async(Dispatchers.IO) {
                        repeat(total / 50) {
                            val (api, session) = nuevoCliente(server)
                            runCatching { DefaultAuthRepository(api, session).login("ana@metrik.pe", "clave-segura-123") }
                                .onFailure { fallas.incrementAndGet() }
                        }
                    }
                }.awaitAll()
            }
            ev.obtenido = "$total inicios de sesión, ${fallas.get()} fallaron, ${server.requestCount} peticiones, $ms ms (${total * 1000L / maxOf(ms, 1)} inicios/s)"
            assertEquals(0, fallas.get())
            assertEquals(total * 2, server.requestCount)
        } finally {
            server.close()
        }
    }
}
