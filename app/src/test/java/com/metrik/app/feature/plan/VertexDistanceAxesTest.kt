package com.metrik.app.feature.plan

import com.metrik.app.core.geometry.Geometry
import com.metrik.app.core.geometry.Point
import com.metrik.app.testing.EvidenceRule
import com.metrik.app.testing.Evidencia
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** «Por los ejes» en un ambiente interior sigue las paredes, no los ejes del celular. */
class VertexDistanceAxesTest {
    @get:Rule val ev = EvidenceRule()

    @Test
    @Evidencia(
        id = "FU-139", nombre = "«Por los ejes» va pegado a las paredes en interiores", requisito = "RF-07",
        objetivo = "Verificar que la distancia por los ejes entre dos esquinas de un ambiente interior se mide en la "
            + "dirección de las paredes y no depende de cómo se sostuvo el celular al empezar; la línea recta no cambia.",
        entrada = "Sala en L de «sala prueba 2» (muros 2,11 / 1,11 / 1,27 / 2,69 / 0,84 / 3,80 m) girada 21° y 70°; "
            + "distancia de V1 a V3",
        esperado = "Línea recta 2,38 m y por los ejes 2,11 + 1,11 = 3,22 m en ambos giros; un terreno GPS (sin enderezar) "
            + "conserva sus ejes norte–este",
    )
    fun porLosEjesSigueLasParedes() {
        val sala = listOf(Point(0.0, 0.0), Point(0.0, 2.11), Point(1.11, 2.11), Point(1.11, 0.84), Point(3.80, 0.84), Point(3.80, 0.0))
        fun girar(deg: Double): List<Point> {
            val t = Math.toRadians(deg)
            return sala.map { Point(it.x * Math.cos(t) - it.y * Math.sin(t) + 4.0, it.x * Math.sin(t) + it.y * Math.cos(t) - 1.0) }
        }
        val a = distanceFrame(girar(21.0), straighten = true)
        val b = distanceFrame(girar(70.0), straighten = true)
        val gps = girar(21.0)
        val recta = Geometry.euclidean(a[0], a[2])
        val ejesA = Geometry.manhattan(a[0], a[2])
        val ejesB = Geometry.manhattan(b[0], b[2])
        val ejesGps = Geometry.manhattan(distanceFrame(gps, straighten = false)[0], gps[2])

        ev.obtenido = "recta=%.2f m; por los ejes girada 21°=%.2f m, girada 70°=%.2f m; terreno GPS (sin enderezar)=%.2f m"
            .format(java.util.Locale.US, recta, ejesA, ejesB, ejesGps)
        assertEquals(2.38, recta, 0.005)
        assertEquals(3.22, ejesA, 1e-6)
        assertEquals(3.22, ejesB, 1e-6)
        assertEquals(Geometry.manhattan(gps[0], gps[2]), ejesGps, 1e-12)
    }
}
