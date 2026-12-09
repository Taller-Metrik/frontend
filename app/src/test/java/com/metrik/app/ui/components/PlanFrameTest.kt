package com.metrik.app.ui.components

import com.metrik.app.core.geometry.Point
import com.metrik.app.testing.EvidenceRule
import com.metrik.app.testing.Evidencia
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Encuadre del dibujo del plano en el lienzo. */
class PlanFrameTest {
    @get:Rule val ev = EvidenceRule()

    @Test
    @Evidencia(
        id = "FU-128", nombre = "La figura se dibuja centrada en el lienzo", requisito = "RF-04, RNF (usabilidad)",
        objetivo = "Verificar que el plano, una línea recta o el primer punto se dibujan en el centro del lienzo y no "
            + "pegados a un costado, y que con el plano listo el trazo crudo (que deriva) no lo descentra.",
        entrada = "Lienzo 1000×600 px: ambiente en L con trazo crudo desviado 8 m a la derecha; un solo punto "
            + "(inicio de la medición); una pared recta de 4 m",
        esperado = "El centro de la figura cae en el centro del lienzo (500, 300) en los tres casos",
    )
    fun figuraCentrada() {
        val w = 1000f
        val h = 600f
        val ele = listOf(Point(0.0, 0.0), Point(6.0, 0.0), Point(6.0, 3.0), Point(3.0, 3.0), Point(3.0, 5.0), Point(0.0, 5.0))
        val trazoDesviado = ele + Point(14.0, 2.0)
        val plano = planFrame(ele, trazoDesviado, w, h)
        val centroPlano = plano.map(Point(3.0, 2.5))

        val punto = Point(12.0, -7.0)
        val inicio = planFrame(emptyList(), listOf(punto), w, h).map(punto)

        val pared = listOf(Point(0.0, 0.0), Point(4.0, 0.0))
        val recta = planFrame(emptyList(), pared, w, h)
        val centroPared = recta.map(Point(2.0, 0.0))

        ev.obtenido = "plano=(${centroPlano.x}, ${centroPlano.y}), punto=(${inicio.x}, ${inicio.y}), " +
            "pared=(${centroPared.x}, ${centroPared.y})"
        assertEquals(w / 2, centroPlano.x, 0.5f)
        assertEquals(h / 2, centroPlano.y, 0.5f)
        assertEquals(w / 2, inicio.x, 0.5f)
        assertEquals(h / 2, inicio.y, 0.5f)
        assertEquals(w / 2, centroPared.x, 0.5f)
        assertEquals(h / 2, centroPared.y, 0.5f)
    }

    @Test
    @Evidencia(
        id = "FU-137", nombre = "El plano interior se dibuja derecho y siempre igual", requisito = "RF-04, RNF (usabilidad)",
        objetivo = "Verificar que un ambiente interior se dibuja con los muros horizontales y verticales y con el lado "
            + "más largo acostado, sin importar hacia dónde se empezó a caminar (ejes de ARCore o de los pasos).",
        entrada = "Habitación de 3,72 × 0,91 m medida dos veces: girada 14° y girada 83°; ambiente en L girado 20°",
        esperado = "Muros a 0° o 90° (± 0,01°); ambas mediciones de la habitación dan el mismo ancho y alto en pantalla "
            + "(3,72 × 0,91 m) y el centro de la figura queda en el centro del lienzo",
    )
    fun planoDerecho() {
        fun girar(ps: List<Point>, deg: Double): List<Point> {
            val t = Math.toRadians(deg)
            return ps.map { Point(it.x * Math.cos(t) - it.y * Math.sin(t) + 5.0, it.x * Math.sin(t) + it.y * Math.cos(t) - 2.0) }
        }
        fun derecho(ps: List<Point>) = ps.map(uprightRotation(ps)!!)
        fun anchoAlto(ps: List<Point>) = (ps.maxOf { it.x } - ps.minOf { it.x }) to (ps.maxOf { it.y } - ps.minOf { it.y })
        fun maxDesvio(ps: List<Point>) = ps.indices.maxOf { i ->
            val d = ps[(i + 1) % ps.size] - ps[i]
            val a = Math.toDegrees(Math.atan2(d.y, d.x))
            val r = ((a % 90) + 90) % 90
            minOf(r, 90 - r)
        }
        val hab = listOf(Point(0.0, 0.0), Point(3.72, 0.0), Point(3.72, 0.91), Point(0.0, 0.91))
        val m1 = derecho(girar(hab, 14.0))
        val m2 = derecho(girar(hab, 83.0))
        val ele = derecho(girar(listOf(Point(0.0, 0.0), Point(6.0, 0.0), Point(6.0, 3.0), Point(3.0, 3.0), Point(3.0, 5.0), Point(0.0, 5.0)), 20.0))
        val (w1, h1) = anchoAlto(m1)
        val (w2, h2) = anchoAlto(m2)
        val frame = planFrame(m2, m2, 1000f, 600f)
        val c = frame.map(Point((m2.maxOf { it.x } + m2.minOf { it.x }) / 2, (m2.maxOf { it.y } + m2.minOf { it.y }) / 2))

        ev.obtenido = "medición girada 14°: %.2f × %.2f m; girada 83°: %.2f × %.2f m; desvío máximo de un muro: %.4f°; centro=(%.0f, %.0f)"
            .format(java.util.Locale.US, w1, h1, w2, h2, maxOf(maxDesvio(m1), maxDesvio(m2), maxDesvio(ele)), c.x, c.y)
        assertEquals(0.0, maxOf(maxDesvio(m1), maxDesvio(m2), maxDesvio(ele)), 0.01)
        assertEquals(3.72, w1, 1e-6); assertEquals(0.91, h1, 1e-6)
        assertEquals(w1, w2, 1e-6); assertEquals(h1, h2, 1e-6)
        assertEquals(500f, c.x, 0.5f); assertEquals(300f, c.y, 0.5f)
    }

    @Test
    @Evidencia(
        id = "FU-138", nombre = "El mismo ambiente no sale de cabeza según la esquina de partida", requisito = "RF-04, RNF (usabilidad)",
        objetivo = "Verificar que un ambiente en L medido empezando en esquinas distintas (que dejan el recorrido girado "
            + "180° o 90°) se dibuja igual: la parte con más área arriba.",
        entrada = "Sala en L de 3,81 × 2,09 m (la de «sala prueba 1» y «sala prueba 2»), girada 10°, 190°, 100° y 280°, "
            + "empezando en distintas esquinas",
        esperado = "Las cuatro mediciones dan la misma figura en pantalla (mismas coordenadas ± 1 mm) con la franja ancha arriba",
    )
    fun mismoAmbienteNoSaleDeCabeza() {
        val sala = listOf(Point(0.0, 0.0), Point(3.81, 0.0), Point(3.81, 0.86), Point(1.17, 0.86), Point(1.17, 2.09), Point(0.0, 2.09))
        fun girar(ps: List<Point>, deg: Double, desde: Int): List<Point> {
            val t = Math.toRadians(deg)
            return (ps.indices).map { ps[(it + desde) % ps.size] }
                .map { Point(it.x * Math.cos(t) - it.y * Math.sin(t) - 3.0, it.x * Math.sin(t) + it.y * Math.cos(t) + 7.0) }
        }
        fun dibujo(ps: List<Point>): List<String> {
            val r = ps.map(uprightRotation(ps)!!)
            val x0 = r.minOf { it.x }
            val y0 = r.minOf { it.y }
            return r.map { "%.3f,%.3f".format(java.util.Locale.US, it.x - x0, it.y - y0) }.sorted()
        }
        val formas = listOf(girar(sala, 10.0, 0), girar(sala, 190.0, 3), girar(sala, 100.0, 1), girar(sala, 280.0, 4)).map(::dibujo)
        val arriba = formas[0].map { it.split(",").map(String::toDouble) }.count { it[1] > 1.0 }

        ev.obtenido = "figura con 10°: ${formas[0]}; distintas entre sí: ${formas.distinct().size - 1}; vértices en la mitad de arriba: $arriba de 6"
        formas.forEach { assertEquals(formas[0], it) }
        assertEquals(4, arriba) // la franja de 3,81 m (4 vértices) queda arriba
    }
}
