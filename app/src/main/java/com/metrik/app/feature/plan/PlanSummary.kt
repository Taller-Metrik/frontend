package com.metrik.app.feature.plan

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Pentagon
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.SatelliteAlt
import androidx.compose.material.icons.filled.SquareFoot
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrik.app.core.geometry.PolygonAnalysis
import com.metrik.app.core.geometry.Scale
import com.metrik.app.domain.LocalSurvey
import com.metrik.app.domain.SurveyMode
import com.metrik.app.ui.components.deg
import com.metrik.app.ui.components.m
import com.metrik.app.ui.components.m2
import com.metrik.app.ui.theme.MetrikColors
import java.util.Locale
import kotlin.math.abs

/** true si la suma de los ángulos interiores es la de un polígono cerrado de n lados ((n − 2) × 180°, ± 1°). */
fun anglesOk(a: PolygonAnalysis): Boolean = abs(a.angleSumDeg - a.expectedAngleSumDeg) < 1.0

/** Cuánto terreno representa 1 cm del papel a escala 1:[denominator]. */
fun paperEquivalence(denominator: Int): String = String.format(Locale.US, "1 cm = %.2f m", denominator / 100.0)

private enum class Tone { NEUTRAL, OK, WARN }

/**
 * Resumen del plano (funcionalidad 1). Antes eran seis filas iguales: área y perímetro se perdían entre los demás datos
 * y la suma de ángulos obligaba a comparar «360° (esperado 360°)». Ahora área y perímetro van grandes y lo demás en
 * fichas con ícono y color: verde = bien, ámbar = revisar.
 */
@Composable
fun PlanSummaryCard(survey: LocalSurvey, a: PolygonAnalysis, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KpiTile(Icons.Filled.SquareFoot, "Área", a.areaM2.m2(), Modifier.weight(1f).testTag("plan_area"))
            KpiTile(Icons.Filled.Straighten, "Perímetro", a.perimeterM.m(), Modifier.weight(1f).testTag("plan_perimeter"))
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val modeIcon = when (survey.mode) {
                SurveyMode.INTERIOR -> Icons.Filled.Home
                SurveyMode.EXTERIOR -> Icons.Filled.SatelliteAlt
                SurveyMode.IMPORTED -> Icons.Filled.Map
            }
            InfoChip(modeIcon, survey.mode.shortLabel, Tone.NEUTRAL)
            InfoChip(Icons.Filled.Pentagon, if (a.isConvex) "Convexa" else "Cóncava (${a.concaveVertices.size})", Tone.NEUTRAL)
            val ok = anglesOk(a)
            InfoChip(
                if (ok) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                if (ok) "Ángulos ${a.angleSumDeg.deg()}" else "Ángulos ${a.angleSumDeg.deg()} ≠ ${a.expectedAngleSumDeg.deg()}",
                if (ok) Tone.OK else Tone.WARN,
            )
            InfoChip(
                if (survey.synced) Icons.Filled.CloudDone else Icons.Filled.PhoneAndroid,
                if (survey.synced) "Sincronizado (#${survey.remoteId})" else "Solo en el celular",
                if (survey.synced) Tone.OK else Tone.WARN,
                Modifier.testTag("plan_sync_state"),
            )
        }
    }
}

@Composable
private fun KpiTile(icon: ImageVector, label: String, value: String, modifier: Modifier) {
    Card(modifier) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                Text(label, Modifier.padding(start = 6.dp), style = MaterialTheme.typography.bodySmall)
            }
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun InfoChip(icon: ImageVector, text: String, tone: Tone, modifier: Modifier = Modifier) {
    val (bg, fg) = when (tone) {
        Tone.OK -> MetrikColors.Ok.copy(alpha = 0.16f) to MetrikColors.Ok
        Tone.WARN -> MetrikColors.Warn.copy(alpha = 0.30f) to MaterialTheme.colorScheme.onSurface
        Tone.NEUTRAL -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        modifier.background(bg, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(16.dp), tint = fg)
        Text(text, Modifier.padding(start = 6.dp), style = MaterialTheme.typography.labelLarge, color = fg)
    }
}

/**
 * Escala del plano para imprimir o exportar a CAD. Va en su propia tarjeta con ícono de impresora para no confundirla
 * con la escala del plano de referencia. Debajo, una regla de 1 cm real en la pantalla con lo que representa.
 */
@Composable
fun PaperScaleCard(scale: Int, onScale: (Int) -> Unit, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Print, null, tint = MaterialTheme.colorScheme.primary)
                Text("Escala del plano", Modifier.padding(start = 8.dp), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Scale.STANDARD.forEach { d ->
                    FilterChip(selected = scale == d, onClick = { onScale(d) }, label = { Text("1:$d") }, modifier = Modifier.testTag("scale_$d"))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                CentimeterRuler()
                Spacer(Modifier.width(10.dp))
                Text(paperEquivalence(scale), Modifier.testTag("paper_equivalence"), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/** Regla de 1 cm real (160 dp = 1 pulgada = 2,54 cm), en ámbar como una cinta métrica. */
@Composable
private fun CentimeterRuler() {
    val tick = MaterialTheme.colorScheme.onSurface
    Canvas(Modifier.width((160f / 2.54f).dp).height(16.dp)) {
        val y = size.height / 2
        drawLine(MetrikColors.Amber, Offset(0f, y), Offset(size.width, y), 8f)
        listOf(0f, size.width).forEach { x -> drawLine(tick, Offset(x, 0f), Offset(x, size.height), 3f) }
        drawLine(tick.copy(alpha = 0.5f), Offset(size.width / 2, y - 5f), Offset(size.width / 2, y + 5f), 2f)
    }
}
