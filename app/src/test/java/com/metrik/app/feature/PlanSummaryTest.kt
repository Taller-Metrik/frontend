package com.metrik.app.feature

import com.metrik.app.core.geometry.Geometry
import com.metrik.app.core.geometry.Point
import com.metrik.app.feature.plan.anglesOk
import com.metrik.app.feature.plan.paperEquivalence
import com.metrik.app.testing.EvidenceRule
import com.metrik.app.testing.Evidencia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Resumen y escala del plano (funcionalidad 1). */
class PlanSummaryTest {
    @get:Rule val ev = EvidenceRule()

    @Test
    @Evidencia(
        id = "FU-124", nombre = "Resumen y escala que se entienden de un vistazo", requisito = "RF-06, RF-10",
        objetivo = "Verificar el control de ángulos que se muestra como ✔ o aviso (en vez de comparar números a mano) y la "
            + "equivalencia «1 cm = X m» que acompaña a cada escala.",
        entrada = "Rectángulo 5×4 m; ángulos con 10° de más; escalas 1:20, 1:100 y 1:500",
        esperado = "Rectángulo ✔; ángulos con 10° de más ✘; 1 cm = 0.20 m, 1.00 m y 5.00 m",
    )
    fun resumenYEscala() {
        val rect = Geometry.analyze(listOf(Point(0.0, 0.0), Point(5.0, 0.0), Point(5.0, 4.0), Point(0.0, 4.0)))
        val mal = rect.copy(interiorAnglesDeg = rect.interiorAnglesDeg.mapIndexed { i, a -> if (i == 0) a + 10 else a })
        val eq = listOf(20, 100, 500).map { paperEquivalence(it) }
        ev.obtenido = "rectángulo=${anglesOk(rect)}, con 10° de más=${anglesOk(mal)}, escalas=$eq"
        assertTrue(anglesOk(rect))
        assertFalse(anglesOk(mal))
        assertEquals(listOf("1 cm = 0.20 m", "1 cm = 1.00 m", "1 cm = 5.00 m"), eq)
    }
}
