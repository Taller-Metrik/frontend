package com.metrik.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.metrik.app.core.geometry.Geometry
import com.metrik.app.core.geometry.Point
import com.metrik.app.core.geometry.Smoothing
import com.metrik.app.ui.theme.MetrikColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Dibuja el esbozo o el plano: trazo crudo (gris), esquinas marcadas, polígono suavizado y cotas.
 * El eje Y se invierte para que el norte del recorrido quede hacia arriba.
 * Con [straighten] (planos interiores terminados) la figura se gira para que los muros queden horizontales y
 * verticales: en interiores los ejes de ARCore o de los pasos dependen de cómo se sostuvo el celular al empezar.
 */
@Composable
fun PlanDrawing(
    modifier: Modifier = Modifier,
    track: List<Point> = emptyList(),
    corners: List<Point> = emptyList(),
    polygon: List<Point> = emptyList(),
    current: Point? = null,
    /** Punto de partida fijo (verde, «Inicio») mientras se recorre. */
    start: Point? = null,
    showDimensions: Boolean = true,
    numberWalls: Boolean = false, // "M1 · 6.00 m" y punto verde en la esquina de inicio (validación con wincha)
    straighten: Boolean = false,
) {
    val measurer = rememberTextMeasurer()
    val labelColor = MaterialTheme.colorScheme.onSurface
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val turn = if (straighten) uprightRotation(polygon) else null
    val track = turn?.let { t -> track.map(t) } ?: track
    val corners = turn?.let { t -> corners.map(t) } ?: corners
    val current = current?.let { turn?.invoke(it) ?: it }
    val start = start?.let { turn?.invoke(it) ?: it }
    val polygon = turn?.let { t -> polygon.map(t) } ?: polygon
    Canvas(modifier.fillMaxSize().testTag("plan_drawing")) {
        val all = track + corners + polygon + listOfNotNull(current, start)
        if (all.isEmpty()) return@Canvas
        val frame = planFrame(polygon, all, size.width, size.height)
        val s = frame.scale
        fun map(p: Point) = frame.map(p)

        drawGrid(s, gridColor)

        if (track.size > 1) {
            val path = Path().apply {
                moveTo(map(track[0]).x, map(track[0]).y)
                track.drop(1).forEach { lineTo(map(it).x, map(it).y) }
            }
            drawPath(path, MetrikColors.Track, style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }

        if (polygon.size >= 3) {
            val path = Path().apply {
                moveTo(map(polygon[0]).x, map(polygon[0]).y)
                polygon.drop(1).forEach { lineTo(map(it).x, map(it).y) }
                close()
            }
            drawPath(path, MetrikColors.Wall.copy(alpha = 0.08f))
            drawPath(path, MetrikColors.Wall, style = Stroke(width = 7f, join = StrokeJoin.Miter))
            if (showDimensions) {
                for (i in polygon.indices) {
                    val a = polygon[i]
                    val b = polygon[(i + 1) % polygon.size]
                    val mid = map(Point((a.x + b.x) / 2, (a.y + b.y) / 2))
                    val label = measurer.measure(
                        (if (numberWalls) "M${i + 1} · " else "") + Geometry.euclidean(a, b).m(),
                        TextStyle(fontSize = 12.sp, color = labelColor, background = MetrikColors.Amber.copy(alpha = 0.85f)),
                    )
                    drawText(label, topLeft = Offset(mid.x - label.size.width / 2, mid.y - label.size.height / 2))
                }
            }
        }

        if (numberWalls && polygon.isNotEmpty()) drawCircle(MetrikColors.Ok, radius = 12f, center = map(polygon[0]))
        corners.forEach { drawCircle(MetrikColors.Corner, radius = 9f, center = map(it)) }
        start?.let {
            drawCircle(MetrikColors.Ok, radius = 13f, center = map(it))
            drawCircle(MetrikColors.Petrol, radius = 13f, center = map(it), style = Stroke(3f))
            val label = measurer.measure("Inicio", TextStyle(fontSize = 11.sp, color = labelColor))
            drawText(label, topLeft = map(it) + Offset(16f, -label.size.height / 2f))
        }
        current?.let {
            drawCircle(MetrikColors.Amber, radius = 14f, center = map(it))
            drawCircle(MetrikColors.Petrol, radius = 14f, center = map(it), style = Stroke(3f))
        }
    }
}

/** Escala (px por metro) y centro del encuadre: la figura se dibuja en el centro del lienzo. */
internal class PlanFrame(val scale: Float, val cx: Double, val cy: Double, val width: Float, val height: Float) {
    /** Metros → píxeles, con el eje Y invertido (norte hacia arriba). */
    fun map(p: Point) = Offset(width / 2 + ((p.x - cx) * scale).toFloat(), height / 2 - ((p.y - cy) * scale).toFloat())
}

/**
 * Encuadre del dibujo en un lienzo de [width]×[height] px. Con el plano listo (3+ vértices) se encuadra el polígono,
 * porque el trazo crudo puede derivar y descentrarlo; mientras se mide se encuadra todo lo dibujado ([all]).
 * Se centra en el medio de la figura: un punto o una línea recta (lado de menos de 1 m) quedan en el centro y no
 * pegados a un costado.
 */
internal fun planFrame(polygon: List<Point>, all: List<Point>, width: Float, height: Float): PlanFrame {
    val frame = if (polygon.size >= 3) polygon else all
    val pad = min(110f, min(width, height) * 0.2f) // margen para que las cotas no se corten
    val minX = frame.minOf { it.x }
    val maxX = frame.maxOf { it.x }
    val minY = frame.minOf { it.y }
    val maxY = frame.maxOf { it.y }
    val spanX = (maxX - minX).coerceAtLeast(1.0)
    val spanY = (maxY - minY).coerceAtLeast(1.0)
    val s = min((width - 2 * pad) / spanX, (height - 2 * pad) / spanY).toFloat()
    return PlanFrame(s, (minX + maxX) / 2, (minY + maxY) / 2, width, height)
}

/**
 * Giro que endereza el plano: lleva la orientación dominante de los muros (media circular de 4θ, la misma del
 * suavizado) a 0°, si la figura queda más alta que ancha la acuesta (90° más) y, si queda de cabeza, la voltea (180°). Así un mismo ambiente medido
 * empezando hacia distintos lados se dibuja siempre igual. Solo cambia el dibujo, no los datos ni el DXF.
 */
internal fun uprightRotation(polygon: List<Point>): ((Point) -> Point)? {
    if (polygon.size < 3) return null
    val edges = polygon.indices.map { i -> polygon[(i + 1) % polygon.size] - polygon[i] }
    fun rot(t: Double): (Point) -> Point = { p -> Point(p.x * cos(t) - p.y * sin(t), p.x * sin(t) + p.y * cos(t)) }
    var theta = -Smoothing.dominantOrientation(edges)
    val r = polygon.map(rot(theta))
    if (r.maxOf { it.y } - r.minOf { it.y } > r.maxOf { it.x } - r.minOf { it.x } + 1e-9) theta += PI / 2
    // Derecho o de cabeza (180°) depende de la esquina donde se empezó: se elige el que deja la parte con más área
    // arriba (y, si está pareja, a la izquierda), que no depende del punto de partida.
    val q = polygon.map(rot(theta))
    val c = areaCentroid(q)
    val dx = c.x - (q.maxOf { it.x } + q.minOf { it.x }) / 2
    val dy = c.y - (q.maxOf { it.y } + q.minOf { it.y }) / 2
    val tol = 1e-3 * maxOf(q.maxOf { it.x } - q.minOf { it.x }, q.maxOf { it.y } - q.minOf { it.y })
    if (dy < -tol || (kotlin.math.abs(dy) <= tol && dx > tol)) theta += PI
    return rot(theta)
}

/** Centro de masa del área del polígono (no el promedio de los vértices). */
private fun areaCentroid(p: List<Point>): Point {
    var a = 0.0
    var cx = 0.0
    var cy = 0.0
    for (i in p.indices) {
        val u = p[i]
        val v = p[(i + 1) % p.size]
        val k = u.x * v.y - v.x * u.y
        a += k; cx += (u.x + v.x) * k; cy += (u.y + v.y) * k
    }
    return if (kotlin.math.abs(a) < 1e-12) Point(p.sumOf { it.x } / p.size, p.sumOf { it.y } / p.size) else Point(cx / (3 * a), cy / (3 * a))
}

/** Cuadrícula de 1 m. */
private fun DrawScope.drawGrid(pxPerMeter: Float, color: androidx.compose.ui.graphics.Color) {
    if (pxPerMeter < 6f) return
    val effect = PathEffect.dashPathEffect(floatArrayOf(4f, 8f))
    var x = 0f
    while (x < size.width) { drawLine(color, Offset(x, 0f), Offset(x, size.height), 1f, pathEffect = effect); x += pxPerMeter }
    var y = 0f
    while (y < size.height) { drawLine(color, Offset(0f, y), Offset(size.width, y), 1f, pathEffect = effect); y += pxPerMeter }
}
