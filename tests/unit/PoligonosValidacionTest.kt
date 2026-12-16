package com.metrik.app.core.geometry

import com.metrik.app.testing.EvidenceRule
import com.metrik.app.testing.Evidencia
import com.metrik.app.testing.simulateWalk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Validación computacional con polígonos de área y perímetro EXACTOS (fórmula, no medición).
 * Para cada figura, y con 10 semillas fijas de ruido (3 cm, recorrido rotado 20°), se compara contra el valor exacto:
 *   · ANTES  = trazo crudo (sin suavizar): shoelace del trazo y su longitud de camino;
 *   · DESPUÉS = salida de Smoothing.smoothTrack (el plano que la app exporta).
 * Los errores NO se acotan con asserts: se registran tal cual (incluso si salen malos o el suavizado falla).
 * Solo se exige lo determinista: que la geometría exacta (sin ruido) coincida con la fórmula.
 * Salida: build/validacion/<figura>.json (lo consolida scripts/pruebas_a_json.py).
 */
class PoligonosValidacionTest {
    @get:Rule val ev = EvidenceRule()

    private class Figura(val nombre: String, val tipo: String, val vertices: List<Point>, val areaExacta: Double, val perimetroExacto: Double)

    private fun p(x: Double, y: Double) = Point(x, y)

    private val figuras = mapOf(
        "rectangulo" to Figura("Rectángulo 5×4", "convexo ortogonal", listOf(p(0.0, 0.0), p(5.0, 0.0), p(5.0, 4.0), p(0.0, 4.0)), 20.0, 18.0),
        "ele" to Figura("Ambiente en L", "cóncavo ortogonal", listOf(p(0.0, 0.0), p(6.0, 0.0), p(6.0, 2.0), p(2.0, 2.0), p(2.0, 6.0), p(0.0, 6.0)), 20.0, 24.0),
        "u" to Figura("Ambiente en U", "cóncavo ortogonal", listOf(p(0.0, 0.0), p(6.0, 0.0), p(6.0, 5.0), p(4.0, 5.0), p(4.0, 2.0), p(2.0, 2.0), p(2.0, 5.0), p(0.0, 5.0)), 24.0, 28.0),
        "triangulo" to Figura("Triángulo 3-4-5 m", "convexo no ortogonal", listOf(p(0.0, 0.0), p(4.0, 0.0), p(0.0, 3.0)), 6.0, 12.0),
        "trapecio" to Figura("Trapecio", "convexo no ortogonal", listOf(p(0.0, 0.0), p(6.0, 0.0), p(5.0, 3.0), p(1.0, 3.0)), 15.0, 10.0 + 2 * sqrt(10.0)),
        "hexagono" to Figura("Hexágono regular (lado 3 m)", "convexo no ortogonal",
            (0 until 6).map { p(3.0 * cos(it * PI / 3), 3.0 * sin(it * PI / 3)) }, 1.5 * sqrt(3.0) * 9.0, 18.0),
        "estrella" to figuraEstrella(),
    )

    private fun figuraEstrella(): Figura {
        val r1 = 3.0
        val r2 = r1 * sin(Math.toRadians(18.0)) / sin(Math.toRadians(54.0)) // estrella regular de 5 puntas
        val v = (0 until 10).map { val r = if (it % 2 == 0) r1 else r2; val a = PI / 2 + it * PI / 5; p(r * cos(a), r * sin(a)) }
        val area = 10 * 0.5 * r1 * r2 * sin(PI / 5)
        val per = 10 * sqrt(r1 * r1 + r2 * r2 - 2 * r1 * r2 * cos(PI / 5))
        return Figura("Estrella de 5 puntas (R=3 m)", "cóncavo no ortogonal", v, area, per)
    }

    private fun pct(medido: Double, exacto: Double) = (medido - exacto) / exacto * 100.0
    private fun f(x: Double) = String.format(Locale.US, "%.3f", x)
    private fun num(x: Double) = if (x.isFinite()) f(x) else "null"

    private fun medir(clave: String): String {
        val fig = figuras.getValue(clave)
        // Determinista: la geometría exacta de la app coincide con la fórmula
        assertEquals(fig.areaExacta, Geometry.area(fig.vertices), 1e-9)
        assertEquals(fig.perimetroExacto, Geometry.perimeter(fig.vertices), 1e-9)

        val filas = mutableListOf<String>()
        var okSuav = 0
        val eAreaAntes = mutableListOf<Double>(); val ePerAntes = mutableListOf<Double>()
        val eAreaDesp = mutableListOf<Double>(); val ePerDesp = mutableListOf<Double>()
        for (seed in 1..10) {
            val trazo = simulateWalk(fig.vertices, seed = seed)
            val aAntes = pct(Geometry.area(trazo), fig.areaExacta)
            val pAntes = pct(Smoothing.pathLength(trazo), fig.perimetroExacto)
            var aDesp = Double.NaN; var pDesp = Double.NaN; var falla = ""
            try {
                val s = Smoothing.smoothTrack(trazo).vertices
                aDesp = pct(Geometry.area(s), fig.areaExacta); pDesp = pct(Geometry.perimeter(s), fig.perimetroExacto)
                okSuav++
            } catch (e: GeometryException) { falla = e.message ?: "GeometryException" }
            eAreaAntes += abs(aAntes); ePerAntes += abs(pAntes)
            if (aDesp.isFinite()) { eAreaDesp += abs(aDesp); ePerDesp += abs(pDesp) }
            filas += "{\"semilla\":$seed,\"error_area_antes_pct\":${num(aAntes)},\"error_perimetro_antes_pct\":${num(pAntes)}," +
                "\"error_area_despues_pct\":${num(aDesp)},\"error_perimetro_despues_pct\":${num(pDesp)},\"fallo_suavizado\":\"${falla.replace("\"", "'")}\"}"
        }
        fun media(l: List<Double>) = if (l.isEmpty()) Double.NaN else l.average()
        val json = "{\"figura\":\"${fig.nombre}\",\"tipo\":\"${fig.tipo}\",\"area_exacta_m2\":${f(fig.areaExacta)},\"perimetro_exacto_m\":${f(fig.perimetroExacto)}," +
            "\"ruido_m\":0.03,\"semillas\":10,\"suavizado_exitoso\":$okSuav," +
            "\"media_abs_error_area_antes_pct\":${num(media(eAreaAntes))},\"media_abs_error_perimetro_antes_pct\":${num(media(ePerAntes))}," +
            "\"media_abs_error_area_despues_pct\":${num(media(eAreaDesp))},\"media_abs_error_perimetro_despues_pct\":${num(media(ePerDesp))}," +
            "\"corridas\":[${filas.joinToString(",")}]}"
        File("build/validacion").apply { mkdirs() }.resolve("$clave.json").writeText(json)
        ev.obtenido = "${fig.nombre} (exacto ${f(fig.areaExacta)} m², ${f(fig.perimetroExacto)} m) · |error| medio área: antes ${f(media(eAreaAntes))}% → " +
            "después ${f(media(eAreaDesp))}% · perímetro: antes ${f(media(ePerAntes))}% → después ${f(media(ePerDesp))}% · suavizado OK ${okSuav}/10"
        assertTrue(filas.size == 10)
        return json
    }

    private fun meta(clave: String) = "Figura '$clave' con área/perímetro exactos, 10 semillas, ruido 3 cm"

    @Test @Evidencia(id = "FU-120", nombre = "Error de área y perímetro: rectángulo (antes y después de suavizar)", requisito = "RF-06",
        objetivo = "Medir el error contra el valor exacto antes y después del suavizado.", entrada = "Rectángulo 5×4 m", esperado = "Se registra el error; la geometría exacta coincide con la fórmula")
    fun rectangulo() { medir("rectangulo") }

    @Test @Evidencia(id = "FU-121", nombre = "Error de área y perímetro: ambiente en L (cóncavo)", requisito = "RF-06",
        objetivo = "Medir el error en un polígono cóncavo ortogonal.", entrada = "L de 20 m², 24 m", esperado = "Se registra el error")
    fun ele() { medir("ele") }

    @Test @Evidencia(id = "FU-122", nombre = "Error de área y perímetro: ambiente en U (cóncavo)", requisito = "RF-06",
        objetivo = "Medir el error en un polígono cóncavo ortogonal con dos entrantes.", entrada = "U de 24 m², 28 m", esperado = "Se registra el error")
    fun u() { medir("u") }

    @Test @Evidencia(id = "FU-123", nombre = "Error de área y perímetro: triángulo (convexo no ortogonal)", requisito = "RF-06",
        objetivo = "Medir el error en un polígono con ángulos distintos de 90°.", entrada = "Triángulo 3-4-5 m: 6 m², 12 m", esperado = "Se registra el error")
    fun triangulo() { medir("triangulo") }

    @Test @Evidencia(id = "FU-124", nombre = "Error de área y perímetro: trapecio (convexo)", requisito = "RF-06",
        objetivo = "Medir el error en un polígono convexo con lados oblicuos.", entrada = "Trapecio: 15 m²", esperado = "Se registra el error")
    fun trapecio() { medir("trapecio") }

    @Test @Evidencia(id = "FU-125", nombre = "Error de área y perímetro: hexágono regular (convexo)", requisito = "RF-06",
        objetivo = "Medir el error en un polígono regular de 6 lados.", entrada = "Hexágono de lado 3 m", esperado = "Se registra el error")
    fun hexagono() { medir("hexagono") }

    @Test @Evidencia(id = "FU-126", nombre = "Error de área y perímetro: estrella de 5 puntas (cóncavo)", requisito = "RF-06",
        objetivo = "Medir el error en el caso más adverso pedido: estrella de 5 puntas.", entrada = "Estrella regular R=3 m", esperado = "Se registra el error (puede ser grande o el suavizado puede fallar)")
    fun estrella() { medir("estrella") }
}
