package com.metrik.app.feature

import com.metrik.app.core.geometry.Point
import com.metrik.app.feature.plan.DxfPlan
import com.metrik.app.testing.EvidenceRule
import com.metrik.app.testing.Evidencia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Plano oficial en DXF (LibreCAD/AutoCAD) frente al recorrido, anclado en el punto de partida (observación del profesor). */
class DxfPlanTest {
    @get:Rule val ev = EvidenceRule()

    private val plano = listOf(Point(0.0, 0.0), Point(10.0, 0.0), Point(10.0, 5.0), Point(0.0, 5.0))

    private fun girar(p: Point, deg: Double, dx: Double, dy: Double): Point {
        val a = Math.toRadians(deg)
        return Point(p.x * Math.cos(a) - p.y * Math.sin(a) + dx, p.x * Math.sin(a) + p.y * Math.cos(a) + dy)
    }

    @Test
    @Evidencia(
        id = "FU-130", nombre = "El plano DXF queda anclado en el punto de partida del recorrido", requisito = "RF-11, RF-13",
        objetivo = "Verificar que H1 del recorrido cae exactamente en el punto de partida del plano (ya no aparece corrido) "
            + "y que el giro se calcula alrededor de ese punto.",
        entrada = "Plano 10 × 5 m; recorrido igual pero girado 35° y empezando en (7, -3) (coordenadas del odómetro)",
        esperado = "H1 dibujado en (0, 0); error 0 en todos los hitos, área y perímetro; giro −35°",
    )
    fun ancladoEnElPuntoDePartida() {
        val caminata = plano.map { girar(it, 35.0, 7.0, -3.0) }
        val c = DxfPlan.compare(caminata, plano)
        ev.obtenido = "H1=${c.walkOnPlan[0]}, errores=${c.vertexErrorsM}, giro=${"%.1f".format(c.rotationDeg)}°"
        assertEquals(0.0, c.walkOnPlan[0].x, 1e-9)
        assertEquals(0.0, c.walkOnPlan[0].y, 1e-9)
        c.vertexErrorsM.forEach { assertEquals(0.0, it, 1e-6) }
        assertEquals(0.0, c.areaErrorPct, 1e-6)
        assertEquals(0.0, c.perimeterErrorPct, 1e-6)
        assertEquals(-35.0, c.rotationDeg, 1e-6)
    }

    @Test
    @Evidencia(
        id = "FU-131", nombre = "Error del recorrido frente a las medidas oficiales del plano", requisito = "RF-13, RF-14",
        objetivo = "Verificar el error de área, perímetro y de cada esquina cuando el recorrido mide distinto que el plano.",
        entrada = "Plano 10 × 5 m; recorrido 10,5 × 5 m que parte de la misma esquina",
        esperado = "Área 52,5 vs 50 m² (5 %), perímetro 31 vs 30 m (3,33 %), errores por esquina > 0 salvo H1",
    )
    fun errorFrenteAlPlano() {
        val caminata = listOf(Point(0.0, 0.0), Point(10.5, 0.0), Point(10.5, 5.0), Point(0.0, 5.0))
        val c = DxfPlan.compare(caminata, plano)
        ev.obtenido = "área ${c.measuredAreaM2} vs ${c.planAreaM2} (${"%.2f".format(c.areaErrorPct)} %), perímetro " +
            "${c.measuredPerimeterM} vs ${c.planPerimeterM} (${"%.2f".format(c.perimeterErrorPct)} %), errores=${c.vertexErrorsM}"
        assertEquals(5.0, c.areaErrorPct, 1e-6)
        assertEquals(3.3333, c.perimeterErrorPct, 1e-3)
        assertEquals(0.0, c.vertexErrorsM[0], 1e-9)
        assertTrue(c.vertexErrorsM.drop(1).all { it > 0.0 })
        assertTrue(c.vertexMaeM > 0.0)
    }

    @Test
    @Evidencia(
        id = "FU-132", nombre = "Busca qué esquina del plano es el punto de partida y en qué sentido se caminó", requisito = "RF-11",
        objetivo = "Verificar que, si el recorrido empezó en otra esquina o en sentido contrario al dibujo, se encuentra la "
            + "esquina de partida del plano y el sentido, y también se puede elegir a mano.",
        entrada = "Plano 10 × 5 m dibujado antihorario desde (0,0); recorrido que empieza en la esquina (10, 5) y va horario",
        esperado = "Esquina de partida automática = 3 (índice 2), sentido invertido, error 0; elegida a mano la 1 → error > 0",
    )
    fun puntoDePartidaYSentido() {
        // Caminata horaria desde la esquina (10, 5): (10,5) → (10,0) → (0,0) → (0,5)
        val caminata = listOf(Point(10.0, 5.0), Point(10.0, 0.0), Point(0.0, 0.0), Point(0.0, 5.0)).map { girar(it, 0.0, 3.0, 3.0) }
        val auto = DxfPlan.compare(caminata, plano)
        val aMano = DxfPlan.compare(caminata, plano, start = 0, reversed = false)
        ev.obtenido = "auto: inicio=${auto.planStart}, invertido=${auto.reversed}, errores=${auto.vertexErrorsM}; " +
            "a mano inicio 0: MAE=${aMano.vertexMaeM}"
        assertEquals(2, auto.planStart)
        assertTrue(auto.reversed)
        auto.vertexErrorsM.forEach { assertEquals(0.0, it, 1e-6) }
        assertTrue(aMano.vertexMaeM > 1.0)
    }

    @Test
    @Evidencia(
        id = "FU-133", nombre = "Plano y recorrido con distinto número de esquinas", requisito = "RF-13",
        objetivo = "Verificar que, si no coinciden las esquinas, igual se comparan área y perímetro y se dibujan anclados.",
        entrada = "Plano 10 × 5 m (4 esquinas); recorrido de 5 esquinas (una a mitad del muro inferior)",
        esperado = "Sin errores por esquina; error de área 0 %; H1 en (0, 0)",
    )
    fun distintoNumeroDeEsquinas() {
        val caminata = listOf(Point(0.0, 0.0), Point(5.0, 0.0), Point(10.0, 0.0), Point(10.0, 5.0), Point(0.0, 5.0))
        val c = DxfPlan.compare(caminata, plano)
        ev.obtenido = "errores=${c.vertexErrorsM}, área=${c.areaErrorPct} %, H1=${c.walkOnPlan[0]}"
        assertTrue(c.vertexErrorsM.isEmpty())
        assertEquals(0.0, c.areaErrorPct, 1e-9)
        assertEquals(0.0, c.walkOnPlan[0].x, 1e-9)
    }
}
