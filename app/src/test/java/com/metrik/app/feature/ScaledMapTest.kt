package com.metrik.app.feature

import com.metrik.app.core.geometry.Point
import com.metrik.app.feature.plan.ScaledMap
import com.metrik.app.testing.EvidenceRule
import com.metrik.app.testing.Evidencia
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Plano de referencia a escala: metros por píxel, centímetros en el plano y ubicación de los hitos sobre la imagen. */
class ScaledMapTest {
    @get:Rule val ev = EvidenceRule()

    @Test
    @Evidencia(
        id = "FU-101", nombre = "Plano importado a escala: 1 cm del plano = 1 m del terreno a 1:100", requisito = "RF-10",
        objetivo = "Verificar que un plano escaneado a escala se lleva a metros con su escala y hoja, que cada lindero se "
            + "convierte a centímetros del plano y que los hitos medidos caen en el píxel correcto de la imagen.",
        entrada = "Hoja A4 (29,7 cm) escaneada a 2970 px; escalas 1:100 y 1:500; lindero de 12,73 m; hito 10 m al este y "
            + "5 m al norte del centro, sin giro y con giro de 90°",
        esperado = "1:100 → 0,01 m/px y 12,73 cm; 1:500 → 0,05 m/px y 2,55 cm; hito en (2500, 500) px; con 90° en (1000, 0) px",
    )
    fun escalaDelPlano() {
        val mpp100 = ScaledMap.metersPerPixel(100, 29.7, 2970)
        val mpp500 = ScaledMap.metersPerPixel(500, 29.7, 2970)
        val cm100 = ScaledMap.paperCm(12.73, 100)
        val cm500 = ScaledMap.paperCm(12.73, 500)
        val center = Point(0.0, 0.0)
        val px = ScaledMap.toImage(Point(10.0, 5.0), center, 0.0, mpp100, Point(1500.0, 1000.0))
        val rotated = ScaledMap.toImage(Point(10.0, 5.0), center, Math.PI / 2, mpp100, Point(1500.0, 1000.0))
        ev.obtenido = "1:100 → ${"%.3f".format(mpp100)} m/px, ${"%.2f".format(cm100)} cm; 1:500 → ${"%.3f".format(mpp500)} m/px, " +
            "${"%.2f".format(cm500)} cm; hito (${"%.0f".format(px.x)}, ${"%.0f".format(px.y)}) px; girado (${"%.0f".format(rotated.x)}, ${"%.0f".format(rotated.y)}) px"
        assertEquals(0.01, mpp100, 1e-9)
        assertEquals(0.05, mpp500, 1e-9)
        assertEquals(12.73, cm100, 1e-9)
        assertEquals(2.546, cm500, 1e-9)
        assertEquals(2500.0, px.x, 1e-6)
        assertEquals(500.0, px.y, 1e-6)
        assertEquals(1000.0, rotated.x, 1e-6)
        assertEquals(0.0, rotated.y, 1e-6)
    }

    @Test
    @Evidencia(
        id = "FU-125", nombre = "Linderos y escala del plano de referencia en datos", requisito = "RF-10",
        objetivo = "Verificar la lista de linderos que se dibuja y se lista (de qué hito a qué hito, largo real y en el "
            + "plano) y la equivalencia de la escala que acompaña a los chips.",
        entrada = "Terreno 10 × 5 m (H1 a H4); escala 1:500",
        esperado = "H1→H2 10 m = 2,0 cm; H2→H3 5 m = 1,0 cm; H4→H1 cierra en H1; 1 cm = 5.00 m",
    )
    fun linderosYEquivalencia() {
        val t = listOf(Point(0.0, 0.0), Point(10.0, 0.0), Point(10.0, 5.0), Point(0.0, 5.0))
        val l = ScaledMap.linderos(t, 500)
        ev.obtenido = "linderos=$l, equivalencia=${ScaledMap.equivalence(500)}"
        assertEquals(4, l.size)
        assertEquals(0 to 1, l[0].from to l[0].to)
        assertEquals(10.0, l[0].lengthM, 1e-9); assertEquals(2.0, l[0].paperCm, 1e-9)
        assertEquals(1.0, l[1].paperCm, 1e-9)
        assertEquals(3 to 0, l[3].from to l[3].to)
        assertEquals("1 cm = 5.00 m", ScaledMap.equivalence(500))
    }

    @Test
    @Evidencia(
        id = "FU-126", nombre = "Error de la caminata frente al plano de referencia", requisito = "RF-13, RF-14 (CU-06)",
        objetivo = "Verificar que, con las esquinas del plano marcadas sobre la imagen, se calcula el error de cada hito "
            + "(tras el mejor giro y traslado, sin cambiar la escala), el error medio y el error del área y del perímetro.",
        entrada = "Caminata 10 × 5 m. Caso 1: el plano es el mismo terreno girado 30° y corrido, a 1:500 sobre una imagen "
            + "de 0,05 m/px. Caso 2: el plano mide 10,5 × 5 m",
        esperado = "Caso 1: error 0 en cada hito, área y perímetro, giro 30°. Caso 2: área plano 52,5 m² (error 4,76 %), "
            + "perímetro plano 31 m (3,23 %), error medio por hito 0,25 m",
    )
    fun errorFrenteAlPlano() {
        val caminata = listOf(Point(0.0, 0.0), Point(10.0, 0.0), Point(10.0, 5.0), Point(0.0, 5.0))
        val mpp = 0.05
        // Esquinas del plano en píxeles de la imagen (y hacia abajo): metros girados 30° y corridos, ÷ 0,05 m/px
        fun toPx(p: Point, ang: Double, dx: Double, dy: Double): Point {
            val x = p.x * Math.cos(ang) - p.y * Math.sin(ang) + dx
            val y = p.x * Math.sin(ang) + p.y * Math.cos(ang) + dy
            return Point(x / mpp, -y / mpp)
        }
        val igual = caminata.map { toPx(it, Math.toRadians(30.0), 20.0, -40.0) }
        val r1 = ScaledMap.compareWithPlan(caminata, igual, mpp)
        val mayor = listOf(Point(0.0, 0.0), Point(10.5, 0.0), Point(10.5, 5.0), Point(0.0, 5.0)).map { toPx(it, 0.0, 3.0, -3.0) }
        val r2 = ScaledMap.compareWithPlan(caminata, mayor, mpp)
        ev.obtenido = "caso 1: errores=${r1.vertexErrorsM}, giro=${"%.1f".format(r1.rotationDeg)}°; caso 2: área plano=" +
            "${"%.2f".format(r2.planAreaM2)} (${"%.2f".format(r2.areaErrorPct)} %), perímetro plano=${"%.2f".format(r2.planPerimeterM)} " +
            "(${"%.2f".format(r2.perimeterErrorPct)} %), error medio=${"%.3f".format(r2.vertexMaeM)} m"
        r1.vertexErrorsM.forEach { assertEquals(0.0, it, 1e-6) }
        assertEquals(0.0, r1.areaErrorPct, 1e-6)
        assertEquals(30.0, r1.rotationDeg, 1e-6)
        assertEquals(52.5, r2.planAreaM2, 1e-6)
        assertEquals(4.7619, r2.areaErrorPct, 1e-3)
        assertEquals(31.0, r2.planPerimeterM, 1e-6)
        assertEquals(3.2258, r2.perimeterErrorPct, 1e-3)
        assertEquals(0.25, r2.vertexMaeM, 1e-6)
    }

    @Test
    @Evidencia(
        id = "FU-127", nombre = "«Alinear» pone la caminata sobre el plano", requisito = "RF-10",
        objetivo = "Verificar que el giro y el desplazamiento del botón «Alinear» llevan cada hito caminado al píxel de su "
            + "esquina del plano (con la misma fórmula que dibuja la caminata sobre la imagen).",
        entrada = "Caminata 10 × 5 m; plano igual girado 30° y corrido; imagen 2000 × 1500 px a 0,05 m/px",
        esperado = "Cada hito cae a menos de 0,001 px de su esquina marcada",
    )
    fun alinearConElPlano() {
        val caminata = listOf(Point(0.0, 0.0), Point(10.0, 0.0), Point(10.0, 5.0), Point(0.0, 5.0))
        val mpp = 0.05
        val ang = Math.toRadians(30.0)
        val planPx = caminata.map {
            val x = it.x * Math.cos(ang) - it.y * Math.sin(ang) + 40.0
            val y = it.x * Math.sin(ang) + it.y * Math.cos(ang) - 30.0
            Point(x / mpp, -y / mpp)
        }
        val c = ScaledMap.compareWithPlan(caminata, planPx, mpp)
        val al = ScaledMap.alignment(c, mpp, 2000, 1500)
        val centerPx = Point(2000 / 2.0 + al.shiftX, 1500 / 2.0 + al.shiftY)
        val dibujados = caminata.map {
            ScaledMap.toImage(it, ScaledMap.centroid(caminata), Math.toRadians(al.rotationDeg.toDouble()), mpp, centerPx)
        }
        val dist = dibujados.zip(planPx).map { (a, b) -> Math.hypot(a.x - b.x, a.y - b.y) }
        ev.obtenido = "giro=${al.rotationDeg}°, desplazamiento=(${al.shiftX}, ${al.shiftY}) px, distancias=$dist"
        dist.forEach { assertEquals(0.0, it, 1e-3) }
    }
}
