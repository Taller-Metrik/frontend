package com.metrik.app.smoke

import com.metrik.app.core.geometry.Geometry
import com.metrik.app.core.geometry.Point
import com.metrik.app.core.geometry.Smoothing
import com.metrik.app.data.remote.ApiClient
import com.metrik.app.data.session.Session
import com.metrik.app.testing.EvidenceRule
import com.metrik.app.testing.Evidencia
import com.metrik.app.testing.FakeSessionStore
import com.metrik.app.testing.simulateWalk
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas de humo: lo mínimo que debe funcionar para que valga la pena probar lo demás.
 * Son rápidas (< 1 s cada una) y se corren primero: si una falla, el resto de las pruebas no tiene sentido.
 */
class HumoTest {
    @get:Rule val ev = EvidenceRule()

    private val rectangulo = listOf(Point(0.0, 0.0), Point(5.0, 0.0), Point(5.0, 4.0), Point(0.0, 4.0))

    @Test
    @Evidencia(
        id = "FH-01", nombre = "Humo: el núcleo geométrico calcula área y perímetro", requisito = "RF-06",
        objetivo = "Comprobar que el cálculo básico responde.", entrada = "Rectángulo 5×4 m", esperado = "20 m² y 18 m",
    )
    fun geometriaBasica() {
        val a = Geometry.area(rectangulo)
        val p = Geometry.perimeter(rectangulo)
        ev.obtenido = "área=$a m², perímetro=$p m"
        assertEquals(20.0, a, 1e-9)
        assertEquals(18.0, p, 1e-9)
    }

    @Test
    @Evidencia(
        id = "FH-02", nombre = "Humo: un recorrido simple se suaviza a un plano de 4 vértices", requisito = "RF-03",
        objetivo = "Comprobar que el suavizado arranca y termina sin error.", entrada = "Recorrido simulado de un rectángulo 5×4 m con ruido",
        esperado = "Plano cerrado de 4 vértices",
    )
    fun suavizadoBasico() {
        val r = Smoothing.smoothTrack(simulateWalk(rectangulo))
        ev.obtenido = "vértices=${r.vertices.size}, cerrado=${r.closed}"
        assertEquals(4, r.vertices.size)
        assertTrue(r.closed)
    }

    @Test
    @Evidencia(
        id = "FH-03", nombre = "Humo: el cliente HTTP llega al servidor y lee la respuesta", requisito = "RNF-09",
        objetivo = "Comprobar que la app puede hablar con la API.", entrada = "GET /projects contra un servidor simulado que responde []",
        esperado = "Lista vacía, 1 petición recibida",
    )
    fun clienteHttp() = runBlocking {
        val server = MockWebServer().apply { start() }
        try {
            server.enqueue(MockResponse.Builder().code(200).addHeader("Content-Type", "application/json").body("[]").build())
            val session = FakeSessionStore(Session(baseUrl = server.url("/api/v1/").toString()))
            val lista = ApiClient({ session.session.value.baseUrl }, { session.session.value.token }).api().projects()
            ev.obtenido = "proyectos=${lista.size}, peticiones=${server.requestCount}"
            assertTrue(lista.isEmpty())
            assertEquals(1, server.requestCount)
        } finally {
            server.close()
        }
    }
}
