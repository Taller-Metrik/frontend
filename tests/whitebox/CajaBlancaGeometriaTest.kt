package com.metrik.app.whitebox

import com.metrik.app.core.geometry.Geometry
import com.metrik.app.core.geometry.GeometryException
import com.metrik.app.core.geometry.Point
import com.metrik.app.core.geometry.Smoothing
import com.metrik.app.testing.EvidenceRule
import com.metrik.app.testing.Evidencia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas de caja blanca: se diseñan mirando el código (Geometry.kt y Smoothing.kt) para recorrer cada rama de las
 * decisiones, incluidos los límites exactos de cada condición. No se mide cobertura con herramienta (no hay JaCoCo),
 * así que no se afirma ningún porcentaje: cada prueba dice qué rama cubre.
 */
class CajaBlancaGeometriaTest {
    @get:Rule val ev = EvidenceRule()

    private fun p(x: Double, y: Double) = Point(x, y)

    @Test
    @Evidencia(
        id = "FB-01", nombre = "snapTurnAngle: ramas dentro y fuera de la tolerancia (límite exacto)", requisito = "RF-02",
        objetivo = "Cubrir ambas ramas de `abs(angulo - cercano) <= tolerancia`, incluido el borde exacto.",
        entrada = "Ángulos 80°, 75° (borde), 74.9°, 100°, 0° y 45° con tolerancia 15°",
        esperado = "80→90, 75→90 (borde incluido), 74.9→74.9, 100→90, 0→0 y 45→45 (empate redondea a 90 y queda fuera)",
    )
    fun snapTurnAngle() {
        val r = listOf(80.0, 75.0, 74.9, 100.0, 0.0, 45.0).map { Smoothing.snapTurnAngle(it) }
        ev.obtenido = "resultados=$r"
        assertEquals(90.0, r[0], 0.0)
        assertEquals(90.0, r[1], 0.0) // 75 está a 15 de 90: la condición usa <=
        assertEquals(74.9, r[2], 0.0) // 74.9 está a 15.1 de 90 (y a 74.9 de 0): no se ajusta
        assertEquals(90.0, r[3], 0.0)
        assertEquals(0.0, r[4], 0.0)
        assertEquals(45.0, r[5], 0.0)
    }

    @Test
    @Evidencia(
        id = "FB-02", nombre = "closureTolerance: piso (base), tramo proporcional y techo de 3 m", requisito = "RF-03",
        objetivo = "Cubrir las tres ramas de minOf(maxOf(base, 5 % del camino), maxOf(base, 3)).",
        entrada = "Caminos de 10 m, 40 m, 100 m y base 5 m",
        esperado = "1.0 (piso), 2.0 (5 % de 40), 3.0 (techo) y base 5 m domina → 5.0",
    )
    fun closureTolerance() {
        val a = Smoothing.closureTolerance(10.0)   // 0.5 < base 1 → 1.0
        val b = Smoothing.closureTolerance(40.0)   // 2.0
        val c = Smoothing.closureTolerance(100.0)  // 5.0 > techo 3 → 3.0
        val d = Smoothing.closureTolerance(100.0, baseM = 5.0) // el techo pasa a ser max(5,3)=5
        ev.obtenido = "10 m→$a, 40 m→$b, 100 m→$c, 100 m con base 5→$d"
        assertEquals(1.0, a, 1e-12)
        assertEquals(2.0, b, 1e-12)
        assertEquals(3.0, c, 1e-12)
        assertEquals(5.0, d, 1e-12)
    }

    @Test
    @Evidencia(
        id = "FB-03", nombre = "trimLoop: trazo corto, sin regreso al inicio y con regreso", requisito = "RF-03",
        objetivo = "Cubrir las tres salidas: menos de 6 puntos, punto más cercano fuera de la tolerancia, y recorte.",
        entrada = "Trazo de 5 puntos; trazo de 10 puntos que no vuelve al inicio; trazo de 10 puntos que pasa junto al inicio en el punto 8",
        esperado = "Igual (5), igual (10), recortado a 9 puntos (índices 0 a 8)",
    )
    fun trimLoop() {
        val corto = List(5) { p(it.toDouble(), 0.0) }
        val lejos = List(10) { p(it * 10.0, 0.0) }
        val vuelve = List(10) { i -> if (i == 8) p(0.2, 0.0) else p(i * 10.0, 0.0) }
        val r1 = Smoothing.trimLoop(corto, 1.0).size
        val r2 = Smoothing.trimLoop(lejos, 1.0).size
        val r3 = Smoothing.trimLoop(vuelve, 1.0).size
        ev.obtenido = "corto=$r1, sin regreso=$r2, con regreso=$r3"
        assertEquals(5, r1)
        assertEquals(10, r2)
        assertEquals(9, r3)
    }

    @Test
    @Evidencia(
        id = "FB-04", nombre = "normalize: duplicados, punto de cierre repetido y menos de 3 vértices", requisito = "RF-06",
        objetivo = "Cubrir las ramas de limpieza de vértices y el error por polígono degenerado.",
        entrada = "Cuadrado con un vértice repetido y con el primer punto repetido al final; dos puntos; tres puntos iguales",
        esperado = "4 vértices en los dos primeros; GeometryException en los dos últimos",
    )
    fun normalize() {
        val cuadrado = listOf(p(0.0, 0.0), p(2.0, 0.0), p(2.0, 2.0), p(0.0, 2.0))
        val conRepetido = listOf(cuadrado[0], cuadrado[1], cuadrado[1], cuadrado[2], cuadrado[3])
        val conCierre = cuadrado + cuadrado[0]
        val n1 = Geometry.normalize(conRepetido).size
        val n2 = Geometry.normalize(conCierre).size
        val e1 = runCatching { Geometry.normalize(listOf(p(0.0, 0.0), p(1.0, 1.0))) }.exceptionOrNull()
        val e2 = runCatching { Geometry.normalize(List(3) { p(1.0, 1.0) }) }.exceptionOrNull()
        ev.obtenido = "repetido→$n1 vértices, cierre→$n2 vértices, 2 puntos→${e1?.javaClass?.simpleName}, 3 iguales→${e2?.javaClass?.simpleName}"
        assertEquals(4, n1)
        assertEquals(4, n2)
        assertTrue(e1 is GeometryException)
        assertTrue(e2 is GeometryException)
    }

    @Test
    @Evidencia(
        id = "FB-05", nombre = "isSimple: lados cruzados, sin cruce y lados que solo se tocan", requisito = "RF-06",
        objetivo = "Cubrir las ramas de segmentsIntersect (cruce propio, sin cruce, contacto en un extremo) y el salto del último lado.",
        entrada = "Moño (lados que se cruzan), cuadrado, y polígono en L con un vértice sobre otro lado (contacto)",
        esperado = "false, true y true",
    )
    fun isSimple() {
        val monio = listOf(p(0.0, 0.0), p(4.0, 4.0), p(4.0, 0.0), p(0.0, 4.0))
        val cuadrado = listOf(p(0.0, 0.0), p(4.0, 0.0), p(4.0, 4.0), p(0.0, 4.0))
        val contacto = listOf(p(0.0, 0.0), p(4.0, 0.0), p(4.0, 4.0), p(2.0, 0.0 + 4.0), p(0.0, 4.0))
        val r = listOf(Geometry.isSimple(monio), Geometry.isSimple(cuadrado), Geometry.isSimple(contacto))
        ev.obtenido = "moño=${r[0]}, cuadrado=${r[1]}, contacto=${r[2]}"
        assertFalse(r[0])
        assertTrue(r[1])
        assertTrue(r[2])
    }

    @Test
    @Evidencia(
        id = "FB-06", nombre = "smoothTrack: menos de 3 puntos distintos y recorrido demasiado corto", requisito = "RF-03",
        objetivo = "Cubrir las dos ramas de error al inicio del suavizado.",
        entrada = "Dos puntos repetidos varias veces; tres puntos separados 1 cm",
        esperado = "GeometryException con 'al menos 3 puntos distintos' y GeometryException por trazo demasiado corto",
    )
    fun smoothTrackErrores() {
        val e1 = assertThrows(GeometryException::class.java) { Smoothing.smoothTrack(listOf(p(0.0, 0.0), p(0.0, 0.0), p(1.0, 0.0), p(1.0, 0.0))) }
        val e2 = assertThrows(GeometryException::class.java) { Smoothing.smoothTrack(listOf(p(0.0, 0.0), p(0.01, 0.0), p(0.01, 0.01))) }
        ev.obtenido = "1) '${e1.message}' 2) '${e2.message}'"
        assertTrue("3 puntos distintos" in e1.message.orEmpty())
        assertTrue(e2.message.orEmpty().isNotBlank())
    }
}
