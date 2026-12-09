package com.metrik.app.feature.plan

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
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
import kotlin.math.min

/** Colores de la tarjeta: cada uno se repite en el dibujo, en su fila de esquinas y en su resultado. */
private val FromColor = MetrikColors.Petrol
private val OnFromColor = Color.White
private val ToColor = MetrikColors.Amber
private val OnToColor = Color(0xFF2B1D00)
private val StraightColor = MetrikColors.Amber
private val AxisColor = MetrikColors.Corner
private val AxisDash = PathEffect.dashPathEffect(floatArrayOf(18f, 12f))

/**
 * Distancia entre dos esquinas del plano (RF-07). Antes eran dos filas «A» y «B» de chips sin dibujo: no se veía qué
 * esquina era cuál ni qué medía cada número, y se podía elegir la misma esquina dos veces (distancia 0).
 *
 * Ahora el dibujo muestra las dos esquinas con su color (Desde = petróleo, Hasta = ámbar), la línea recta y el camino
 * por los ejes con el mismo trazo que su resultado; tocar una esquina del dibujo la elige como «Hasta». La esquina
 * elegida en una fila no se puede elegir en la otra.
 *
 * Con [straighten] (planos interiores) el plano se endereza antes de medir y dibujar: «Por los ejes» sigue la
 * dirección de las paredes y no la de los ejes del celular al empezar (que dependen de cómo se sostuvo).
 */
@Composable
fun VertexDistanceCard(
    measured: List<Point>,
    from: Int,
    to: Int,
    onFrom: (Int) -> Unit,
    onTo: (Int) -> Unit,
    modifier: Modifier = Modifier,
    straighten: Boolean = false,
) {
    val vertices = distanceFrame(measured, straighten)
    val n = vertices.size
    if (n < 2) return
    val f = from.coerceIn(0, n - 1)
    val t = to.coerceIn(0, n - 1)
    Card(modifier.fillMaxWidth().testTag("vertex_distance")) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Distancia entre vértices", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            DistanceDrawing(vertices, f, t, onTo, Modifier.fillMaxWidth().height(220.dp))
            VertexRow("Desde", FromColor, OnFromColor, n, selected = f, other = t, onPick = onFrom, tag = "from")
            VertexRow("Hasta", ToColor, OnToColor, n, selected = t, other = f, onPick = onTo, tag = "to")
            ResultRow(
                { drawLine(StraightColor, Offset(0f, center.y), Offset(size.width, center.y), 8f, StrokeCap.Round) },
                "Línea recta", Geometry.euclidean(vertices[f], vertices[t]).m(), "dist_euclid",
            )
            ResultRow(
                { drawLine(AxisColor, Offset(0f, center.y), Offset(size.width, center.y), 6f, pathEffect = AxisDash) },
                "Por los ejes", Geometry.manhattan(vertices[f], vertices[t]).m(), "dist_manhattan",
            )
        }
    }
}

/**
 * Coordenadas con que se miden y dibujan las distancias. En interiores se endereza el plano (muros a 0° y 90°, el
 * mismo giro que el dibujo del plano) para que «Por los ejes» vaya pegado a las paredes. La línea recta no cambia.
 */
internal fun distanceFrame(vertices: List<Point>, straighten: Boolean): List<Point> =
    if (straighten) com.metrik.app.ui.components.uprightRotation(vertices)?.let { r -> vertices.map(r) } ?: vertices
    else vertices

/** Proyección del plano al dibujo (norte hacia arriba): la misma para dibujar y para saber qué esquina se tocó. */
private fun projection(vertices: List<Point>, w: Float, h: Float, pad: Float = 40f): (Point) -> Offset {
    val minX = vertices.minOf { it.x }
    val minY = vertices.minOf { it.y }
    val spanX = (vertices.maxOf { it.x } - minX).coerceAtLeast(0.5)
    val spanY = (vertices.maxOf { it.y } - minY).coerceAtLeast(0.5)
    val k = min((w - 2 * pad) / spanX, (h - 2 * pad) / spanY).toFloat()
    val ox = (w - spanX.toFloat() * k) / 2
    val oy = (h - spanY.toFloat() * k) / 2
    return { p -> Offset(ox + ((p.x - minX) * k).toFloat(), h - oy - ((p.y - minY) * k).toFloat()) }
}

@Composable
private fun DistanceDrawing(vertices: List<Point>, from: Int, to: Int, onTo: (Int) -> Unit, modifier: Modifier) {
    val measurer = rememberTextMeasurer()
    val outline = MaterialTheme.colorScheme.onSurfaceVariant
    val idle = MaterialTheme.colorScheme.surfaceVariant
    val idleText = MaterialTheme.colorScheme.onSurface
    Canvas(
        modifier.testTag("vertex_distance_drawing").pointerInput(vertices, from, to) {
            detectTapGestures { tap ->
                val map = projection(vertices, size.width.toFloat(), size.height.toFloat(), 28.dp.toPx())
                val (i, d) = vertices.indices.map { it to (map(vertices[it]) - tap).getDistance() }.minBy { it.second }
                if (d < 32.dp.toPx() && i != from) onTo(i)
            }
        },
    ) {
        val map = projection(vertices, size.width, size.height, 28.dp.toPx())
        // Terreno
        val shape = Path().apply {
            moveTo(map(vertices[0]).x, map(vertices[0]).y)
            vertices.drop(1).forEach { lineTo(map(it).x, map(it).y) }
            close()
        }
        drawPath(shape, MetrikColors.Wall.copy(alpha = 0.08f))
        drawPath(shape, outline.copy(alpha = 0.6f), style = Stroke(3f))
        // Camino por los ejes (debajo) y línea recta (encima)
        val (p0, p1, p2) = PlanViewModel.axisPath(vertices[from], vertices[to]).map(map)
        drawPath(
            Path().apply { moveTo(p0.x, p0.y); lineTo(p1.x, p1.y); lineTo(p2.x, p2.y) }, AxisColor,
            style = Stroke(6f, pathEffect = AxisDash, cap = StrokeCap.Round),
        )
        drawLine(StraightColor, p0, p2, 8f, StrokeCap.Round)
        // Esquinas: las elegidas grandes y con el color de su fila
        vertices.forEachIndexed { i, v ->
            val c = map(v)
            val (fill, text, r) = when (i) {
                from -> Triple(FromColor, OnFromColor, 16.dp.toPx())
                to -> Triple(ToColor, OnToColor, 16.dp.toPx())
                else -> Triple(idle, idleText, 12.dp.toPx())
            }
            drawCircle(fill, r, c)
            drawCircle(outline.copy(alpha = 0.5f), r, c, style = Stroke(2f))
            label(measurer, "V${i + 1}", c, text, if (i == from || i == to) 12 else 10)
        }
    }
}

private fun DrawScope.label(measurer: TextMeasurer, text: String, at: Offset, color: Color, size: Int) {
    val t = measurer.measure(text, TextStyle(fontSize = size.sp, color = color, fontWeight = FontWeight.Bold))
    drawText(t, topLeft = Offset(at.x - t.size.width / 2, at.y - t.size.height / 2))
}

@Composable
private fun VertexRow(
    title: String, color: Color, onColor: Color, n: Int, selected: Int, other: Int, onPick: (Int) -> Unit, tag: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(12.dp)) { drawCircle(color) }
        Text(title, Modifier.width(60.dp).padding(start = 6.dp), fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (0 until n).forEach { i ->
                FilterChip(
                    selected = i == selected, onClick = { onPick(i) }, enabled = i != other, label = { Text("V${i + 1}") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = color, selectedLabelColor = onColor),
                    modifier = Modifier.testTag("${tag}_$i"),
                )
            }
        }
    }
}

@Composable
private fun ResultRow(swatch: DrawScope.() -> Unit, label: String, value: String, tag: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.width(36.dp).height(12.dp), onDraw = swatch)
        Text(label, Modifier.weight(1f).padding(start = 10.dp), style = MaterialTheme.typography.bodyMedium)
        Text(value, Modifier.testTag(tag), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}
