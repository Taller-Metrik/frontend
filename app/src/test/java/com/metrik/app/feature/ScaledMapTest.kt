package com.metrik.app.feature

import com.metrik.app.core.geometry.Point
import com.metrik.app.feature.plan.ScaledMap
import com.metrik.app.testing.EvidenceRule
import com.metrik.app.testing.Evidencia
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Hitos y linderos a escala: centímetros en el plano de cada lindero. (El plano oficial se compara en DxfPlanTest.) */
class ScaledMapTest {
    @get:Rule val ev = EvidenceRule()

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
}
