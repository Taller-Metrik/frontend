package com.metrik.app.feature.plan

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrik.app.core.geometry.Geometry
import com.metrik.app.core.geometry.Point
import com.metrik.app.ui.components.m
import com.metrik.app.ui.theme.MetrikColors
import java.util.Locale
import kotlin.math.min

/** Lado del terreno entre dos hitos: largo real y lo que mide en el plano de referencia. */
data class Lindero(val from: Int, val to: Int, val lengthM: Double, val paperCm: Double)

/**
 * Hitos y linderos a escala (1:50, 1:100, 1:200, 1:500): cuánto mide cada lindero en el papel, para los colindantes.
 * Con 1:100, 1 cm del plano = 1 m del terreno. El plano oficial ya no se importa como imagen sino en DXF de
 * LibreCAD/AutoCAD (ver [DxfPlanCard]), con sus medidas reales y anclado en el punto de partida.
 */
object ScaledMap {
    /** Escalas de plano habituales para terrenos. */
    val SCALES = listOf(50, 100, 200, 500)

    /** Lo que mide en el plano (cm) un largo real [lengthM] a escala 1:[scaleDenominator]. */
    fun paperCm(lengthM: Double, scaleDenominator: Int): Double = lengthM * 100.0 / scaleDenominator

    /** Cuánto terreno representa 1 cm del plano a escala 1:[scaleDenominator]. */
    fun equivalence(scaleDenominator: Int): String = String.format(Locale.US, "1 cm = %.2f m", scaleDenominator / 100.0)

    /** Linderos en el orden del recorrido: H1→H2, H2→H3, …, Hn→H1. */
    fun linderos(vertices: List<Point>, scaleDenominator: Int): List<Lindero> = vertices.indices.map { i ->
        val j = (i + 1) % vertices.size
        val len = Geometry.euclidean(vertices[i], vertices[j])
        Lindero(i, j, len, paperCm(len, scaleDenominator))
    }
}

/**
 * Tarjeta de hitos y linderos del terreno: escala, croquis con el norte y los hitos, tabla Este/Norte y cada lindero con
 * su colindante (al escribirlo, su lado se resalta en ámbar en el croquis).
 */
@Composable
fun ReferenceMapCard(vertices: List<Point>, modifier: Modifier = Modifier) {
    if (vertices.size < 3) return
    var mapScale by rememberSaveable { mutableStateOf(100) }
    var focusedSide by remember { mutableStateOf<Int?>(null) }
    val neighbors = remember(vertices.size) { mutableStateListOf(*Array(vertices.size) { "" }) }

    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Map, null, tint = MaterialTheme.colorScheme.primary)
                Text("Hitos y linderos a escala", Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ScaledMap.SCALES.forEach { d ->
                    FilterChip(mapScale == d, { mapScale = d }, { Text("1:$d") }, modifier = Modifier.testTag("reference_scale_$d"))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.width((160f / 2.54f).dp).height(14.dp)) {
                    drawLine(MetrikColors.Amber, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 8f)
                }
                Text(ScaledMap.equivalence(mapScale), Modifier.padding(start = 10.dp), fontWeight = FontWeight.SemiBold)
            }

            BoundarySketch(vertices, focusedSide, Modifier.fillMaxWidth().height(200.dp))
            HitoTable(vertices)
            ScaledMap.linderos(vertices, mapScale).forEach { l ->
                LinderoRow(
                    l, mapScale, showPaper = true, highlighted = focusedSide == l.from,
                    neighbor = neighbors.getOrElse(l.from) { "" },
                    onNeighbor = { if (l.from < neighbors.size) neighbors[l.from] = it },
                    onFocus = { focused -> focusedSide = if (focused) l.from else focusedSide?.takeIf { it != l.from } },
                )
            }
        }
    }
}

/** Croquis del terreno con el norte arriba, los hitos y el lindero que se está editando en ámbar. */
@Composable
private fun BoundarySketch(vertices: List<Point>, highlighted: Int?, modifier: Modifier) {
    val measurer = rememberTextMeasurer()
    val outline = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(modifier.testTag("boundary_sketch")) {
        val pad = 40.dp.toPx() // lugar para las etiquetas de los hitos, que van por fuera
        val minX = vertices.minOf { it.x }; val minY = vertices.minOf { it.y }
        val spanX = (vertices.maxOf { it.x } - minX).coerceAtLeast(0.5)
        val spanY = (vertices.maxOf { it.y } - minY).coerceAtLeast(0.5)
        val k = min((size.width - 2 * pad) / spanX, (size.height - 2 * pad) / spanY).toFloat()
        val ox = (size.width - spanX.toFloat() * k) / 2; val oy = (size.height - spanY.toFloat() * k) / 2
        fun map(p: Point) = Offset(ox + ((p.x - minX) * k).toFloat(), size.height - oy - ((p.y - minY) * k).toFloat())
        val pts = vertices.map(::map)
        val path = Path().apply { moveTo(pts[0].x, pts[0].y); pts.drop(1).forEach { lineTo(it.x, it.y) }; close() }
        drawPath(path, MetrikColors.Wall.copy(alpha = 0.08f))
        drawPath(path, outline.copy(alpha = 0.7f), style = Stroke(3f))
        highlighted?.let { i -> drawLine(MetrikColors.Amber, pts[i], pts[(i + 1) % pts.size], 10f, StrokeCap.Round) }
        hitos(measurer, pts)
        northArrow(measurer, Offset(size.width - 16.dp.toPx(), 18.dp.toPx()), outline)
    }
}

/**
 * Hitos: un punto en el vértice y la etiqueta «Hn» corrida hacia afuera, en la dirección que abre el ángulo (bisectriz).
 * Así dos esquinas muy cercanas (el extremo de un puente de 2 m) no se tapan entre sí.
 */
private fun DrawScope.hitos(measurer: TextMeasurer, pts: List<Offset>) {
    val n = pts.size
    pts.forEachIndexed { i, p ->
        fun unit(o: Offset) = o.getDistance().let { d -> if (d < 1e-3f) Offset.Zero else o / d }
        val a = unit(pts[(i - 1 + n) % n] - p)
        val b = unit(pts[(i + 1) % n] - p)
        var out = unit(-(a + b))
        if (out == Offset.Zero) out = unit(Offset(-a.y, a.x)) // lados en línea recta: perpendicular
        drawCircle(MetrikColors.Petrol, 5.dp.toPx(), p)
        val t = measurer.measure("H${i + 1}", TextStyle(fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold))
        val c = p + out * 20.dp.toPx()
        val w = t.size.width + 10.dp.toPx(); val h = t.size.height + 4.dp.toPx()
        drawRoundRect(MetrikColors.Petrol, Offset(c.x - w / 2, c.y - h / 2), androidx.compose.ui.geometry.Size(w, h),
            androidx.compose.ui.geometry.CornerRadius(h / 2))
        drawText(t, topLeft = Offset(c.x - t.size.width / 2, c.y - t.size.height / 2))
    }
}

private fun DrawScope.northArrow(measurer: TextMeasurer, top: Offset, color: Color) {
    val h = 22.dp.toPx()
    drawLine(color, top + Offset(0f, h), top, 4f, StrokeCap.Round)
    drawLine(color, top, top + Offset(-6f, 10f), 4f, StrokeCap.Round)
    drawLine(color, top, top + Offset(6f, 10f), 4f, StrokeCap.Round)
    val t = measurer.measure("N", TextStyle(fontSize = 12.sp, color = color, fontWeight = FontWeight.Bold))
    drawText(t, topLeft = Offset(top.x - t.size.width / 2, top.y + h + 2f))
}

/** Tabla de hitos con columnas Este y Norte (en vez de «E 0.09 m · N 0.11 m» en una sola línea). */
@Composable
private fun HitoTable(vertices: List<Point>) {
    val head = MaterialTheme.colorScheme.onSurfaceVariant
    Column {
        Row(Modifier.fillMaxWidth()) {
            Text("Hito", Modifier.weight(1f), color = head, style = MaterialTheme.typography.labelLarge)
            Text("Este", Modifier.weight(1.5f), color = head, style = MaterialTheme.typography.labelLarge)
            Text("Norte", Modifier.weight(1.5f), color = head, style = MaterialTheme.typography.labelLarge)
        }
        vertices.forEachIndexed { i, p ->
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp).testTag("hito_$i"), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    Text("H${i + 1}", Modifier.background(MetrikColors.Petrol, RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 2.dp),
                        color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                }
                Text(p.x.m(), Modifier.weight(1.5f), fontWeight = FontWeight.SemiBold)
                Text(p.y.m(), Modifier.weight(1.5f), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/** Un lindero: de qué hito a qué hito, su largo (y en el plano, si hay plano importado) y su colindante. */
@Composable
private fun LinderoRow(
    l: Lindero, scale: Int, showPaper: Boolean, highlighted: Boolean, neighbor: String,
    onNeighbor: (String) -> Unit, onFocus: (Boolean) -> Unit,
) {
    Column(
        Modifier.fillMaxWidth()
            .background(if (highlighted) MetrikColors.Amber.copy(alpha = 0.15f) else Color.Transparent, RoundedCornerShape(12.dp))
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(Modifier.fillMaxWidth().testTag("lindero_${l.from}"), verticalAlignment = Alignment.CenterVertically) {
            Text("H${l.from + 1} → H${l.to + 1}", Modifier.weight(1f), fontWeight = FontWeight.SemiBold, color = MetrikColors.Petrol)
            Text(l.lengthM.m(), fontWeight = FontWeight.Bold)
            if (showPaper) {
                Text(
                    String.format(Locale.US, "%.1f cm · 1:%d", l.paperCm, scale),
                    Modifier.padding(start = 8.dp).background(MetrikColors.Amber.copy(alpha = 0.35f), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
        OutlinedTextField(
            value = neighbor, onValueChange = onNeighbor,
            label = { Text("Colindante (vecino, calle, acequia…)") }, singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("colindante_${l.from}").onFocusChanged { onFocus(it.isFocused) },
        )
    }
}
