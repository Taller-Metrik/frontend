package com.metrik.app.feature.plan

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrik.app.core.geometry.Geometry
import com.metrik.app.core.geometry.Point
import com.metrik.app.ui.components.m
import com.metrik.app.ui.theme.MetrikColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** Lado del terreno entre dos hitos: largo real y lo que mide en el plano de referencia. */
data class Lindero(val from: Int, val to: Int, val lengthM: Double, val paperCm: Double)

/**
 * Caminata frente al plano de referencia (lo que pidió el profesor: error del perímetro, del área y del plano).
 * [vertexErrorsM]: distancia de cada hito caminado a su esquina del plano tras el mejor giro y traslado (la escala no
 * cambia: la fija el plano). Los errores en % son |medido − plano| / plano.
 */
data class PlanComparison(
    val planAreaM2: Double,
    val planPerimeterM: Double,
    val measuredAreaM2: Double,
    val measuredPerimeterM: Double,
    val areaErrorPct: Double,
    val perimeterErrorPct: Double,
    val vertexErrorsM: List<Double>,
    val vertexMaeM: Double,
    val maxVertexErrorM: Double,
    /** Giro (grados) que lleva la caminata sobre el plano. */
    val rotationDeg: Double,
    /** Centro del plano (metros, y hacia arriba) donde cae el centro de la caminata. */
    val planCenterM: Point,
)

/**
 * Plano de referencia a escala (indicación del profesor): se importa un plano ya escalado (1:50, 1:100, 1:200, 1:500),
 * la medición caminada se pone encima con su tamaño real según esa escala y se ubican los **hitos** (los vértices que
 * marcan los límites del área) frente al plano, para los colindantes. Con 1:100, 1 cm del plano = 1 m del terreno.
 */
object ScaledMap {
    /** Escalas de plano habituales para terrenos. */
    val SCALES = listOf(50, 100, 200, 500)

    /** Hojas: lado largo en cm (el plano escaneado o exportado ocupa la hoja entera). */
    val PAPERS = listOf("A4" to 29.7, "A3" to 42.0, "A2" to 59.4, "A1" to 84.1)

    /** Metros de terreno por píxel de la imagen: la hoja mide [paperLongCm] en su lado largo, que son [imageLongPx] píxeles. */
    fun metersPerPixel(scaleDenominator: Int, paperLongCm: Double, imageLongPx: Int): Double {
        require(scaleDenominator > 0 && paperLongCm > 0 && imageLongPx > 0)
        return paperLongCm / 100.0 * scaleDenominator / imageLongPx
    }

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

    /**
     * Compara la caminata [walked] (metros) con las esquinas del plano [planPx] marcadas en la imagen, en el mismo orden
     * (H1, H2, …), con [metersPerPixel] de la escala del plano. El ajuste es una transformación rígida de mínimos
     * cuadrados (Kabsch 2D: centroides + giro), así el resultado no depende de cómo se alineó a mano.
     */
    fun compareWithPlan(walked: List<Point>, planPx: List<Point>, metersPerPixel: Double): PlanComparison {
        require(walked.size >= 3 && walked.size == planPx.size) { "Marca una esquina del plano por cada hito" }
        val plan = planPx.map { Point(it.x * metersPerPixel, -it.y * metersPerPixel) } // y de la imagen hacia abajo
        val cw = centroid(walked)
        val cp = centroid(plan)
        var dot = 0.0
        var cross = 0.0
        walked.zip(plan).forEach { (w, p) ->
            val a = Point(w.x - cw.x, w.y - cw.y)
            val b = Point(p.x - cp.x, p.y - cp.y)
            dot += a.x * b.x + a.y * b.y
            cross += a.x * b.y - a.y * b.x
        }
        val theta = kotlin.math.atan2(cross, dot)
        val errors = walked.zip(plan).map { (w, p) ->
            val dx = w.x - cw.x
            val dy = w.y - cw.y
            val x = dx * cos(theta) - dy * sin(theta) + cp.x
            val y = dx * sin(theta) + dy * cos(theta) + cp.y
            kotlin.math.hypot(x - p.x, y - p.y)
        }
        val m = Geometry.analyze(walked)
        val r = Geometry.analyze(plan)
        return PlanComparison(
            planAreaM2 = r.areaM2, planPerimeterM = r.perimeterM,
            measuredAreaM2 = m.areaM2, measuredPerimeterM = m.perimeterM,
            areaErrorPct = 100 * kotlin.math.abs(m.areaM2 - r.areaM2) / r.areaM2,
            perimeterErrorPct = 100 * kotlin.math.abs(m.perimeterM - r.perimeterM) / r.perimeterM,
            vertexErrorsM = errors, vertexMaeM = errors.average(), maxVertexErrorM = errors.max(),
            rotationDeg = Math.toDegrees(theta), planCenterM = cp,
        )
    }

    /** Giro (grados) y desplazamiento (píxeles de la imagen) que ponen la caminata sobre el plano según [c] (botón «Alinear»). */
    data class Alignment(val rotationDeg: Float, val shiftX: Float, val shiftY: Float)

    fun alignment(c: PlanComparison, metersPerPixel: Double, imageWidth: Int, imageHeight: Int) = Alignment(
        rotationDeg = c.rotationDeg.toFloat(),
        shiftX = (c.planCenterM.x / metersPerPixel - imageWidth / 2.0).toFloat(),
        shiftY = (-c.planCenterM.y / metersPerPixel - imageHeight / 2.0).toFloat(),
    )

    /** Centro de los hitos (la medición gira alrededor de él al alinearla). */
    fun centroid(vertices: List<Point>) = Point(vertices.sumOf { it.x } / vertices.size, vertices.sumOf { it.y } / vertices.size)

    /**
     * Píxel de la imagen donde cae el hito [p] (metros, x = este, y = norte): la medición se gira [rotationRad] alrededor
     * de [center], se pasa a píxeles con [metersPerPixel] y su centro se pone en [centerPx] (y de la imagen hacia abajo).
     */
    fun toImage(p: Point, center: Point, rotationRad: Double, metersPerPixel: Double, centerPx: Point): Point {
        val dx = p.x - center.x
        val dy = p.y - center.y
        val rx = dx * cos(rotationRad) - dy * sin(rotationRad)
        val ry = dx * sin(rotationRad) + dy * cos(rotationRad)
        return Point(centerPx.x + rx / metersPerPixel, centerPx.y - ry / metersPerPixel)
    }

    /** Lee la imagen achicándola a lo sumo a [maxPx] de lado (un escaneo de 300 ppp no entra en memoria entero). */
    fun decode(context: Context, uri: Uri, maxPx: Int = 2048): Bitmap? = runCatching {
        val cr = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / sample > maxPx) sample *= 2
        cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) }
    }.getOrNull()
}

/**
 * Tarjeta del plano de referencia (funcionalidad 1). Antes era un párrafo de instrucciones, dos filas de chips que se
 * confundían con la escala del plano para imprimir, coordenadas «E 0.09 m · N 0.11 m» y colores fuera de la paleta.
 *
 * Ahora son 3 pasos numerados (importar → escala y hoja → alinear): los pasos 2 y 3 se activan al importar el plano, así
 * no se elige una escala sin plano. Debajo, un croquis del terreno con el norte y los hitos, una tabla Este/Norte y
 * cada lindero con su colindante: al escribir el colindante, su lado se resalta en ámbar en el croquis.
 */
@Composable
fun ReferenceMapCard(vertices: List<Point>, modifier: Modifier = Modifier) {
    if (vertices.size < 3) return
    val context = LocalContext.current
    var uri by rememberSaveable { mutableStateOf<String?>(null) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var mapScale by rememberSaveable { mutableStateOf(100) }
    var paper by rememberSaveable { mutableStateOf("A4") }
    var shiftX by remember { mutableFloatStateOf(0f) } // desplazamiento de la medición, en píxeles de la imagen
    var shiftY by remember { mutableFloatStateOf(0f) }
    var rotation by remember { mutableFloatStateOf(0f) } // grados
    var focusedSide by remember { mutableStateOf<Int?>(null) }
    val neighbors = remember(vertices.size) { mutableStateListOf(*Array(vertices.size) { "" }) }
    // Esquinas del plano marcadas sobre la imagen (píxeles de la imagen), en el orden H1, H2, …
    val planPx = remember { mutableStateListOf<Point>() }
    var marking by remember { mutableStateOf(false) }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { picked ->
        if (picked != null) { uri = picked.toString(); shiftX = 0f; shiftY = 0f; rotation = 0f; planPx.clear(); marking = false }
    }
    LaunchedEffect(uri) {
        val u = uri ?: return@LaunchedEffect
        val b = withContext(Dispatchers.IO) { ScaledMap.decode(context, Uri.parse(u)) }
        bitmap = b
        loadError = if (b == null) "No se pudo abrir la imagen del plano" else null
    }
    val center = remember(vertices) { ScaledMap.centroid(vertices) }
    val paperCm = ScaledMap.PAPERS.first { it.first == paper }.second
    val b = bitmap
    val imported = b != null

    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Map, null, tint = MaterialTheme.colorScheme.primary)
                Text("Plano de referencia a escala", Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }

            Step(1, "Importa el plano escaneado", done = imported, enabled = true) {
                OutlinedButton(onClick = { pick.launch("image/*") }, modifier = Modifier.fillMaxWidth().testTag("reference_import")) {
                    Icon(Icons.Filled.Map, null); Spacer(Modifier.width(6.dp)); Text(if (uri == null) "Importar plano a escala" else "Cambiar plano")
                }
                loadError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }

            Step(2, "Escala y hoja del plano", done = imported, enabled = imported) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ScaledMap.SCALES.forEach { d ->
                        FilterChip(mapScale == d, { mapScale = d }, { Text("1:$d") }, enabled = imported,
                            modifier = Modifier.testTag("reference_scale_$d"))
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ScaledMap.PAPERS.forEach { (name, _) -> FilterChip(paper == name, { paper = name }, { Text(name) }, enabled = imported) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Canvas(Modifier.width((160f / 2.54f).dp).height(14.dp)) {
                        drawLine(MetrikColors.Amber, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 8f)
                    }
                    Text(ScaledMap.equivalence(mapScale), Modifier.padding(start = 10.dp), fontWeight = FontWeight.SemiBold)
                }
            }

            val n = vertices.size
            val mpp = b?.let { ScaledMap.metersPerPixel(mapScale, paperCm, max(it.width, it.height)) }
            val comparison = if (b != null && mpp != null && planPx.size == n) {
                runCatching { ScaledMap.compareWithPlan(vertices, planPx.toList(), mpp) }.getOrNull()
            } else null
            Step(3, "Arrastra y gira con dos dedos", done = comparison != null, enabled = imported) {
                if (b != null && mpp != null) {
                    AlignCanvas(
                        b, vertices, center, mpp, shiftX, shiftY, rotation, marking, planPx,
                        onGesture = { dx, dy, rot -> shiftX += dx; shiftY += dy; rotation -= rot },
                        onTapImage = { p ->
                            if (planPx.size < n) planPx.add(p)
                            if (planPx.size == n) marking = false
                        },
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Giro ${String.format(Locale.US, "%.0f", rotation)}°", Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { shiftX = 0f; shiftY = 0f; rotation = 0f }) { Text("Centrar") }
                    }
                }
            }

            Step(4, "Marca las esquinas del plano", done = comparison != null, enabled = imported) {
                when {
                    marking -> {
                        Text(
                            "Toca H${planPx.size + 1} en el plano", Modifier.testTag("plan_mark_next"),
                            fontWeight = FontWeight.Bold, color = MetrikColors.Corner,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { if (planPx.isNotEmpty()) planPx.removeAt(planPx.lastIndex) }, enabled = planPx.isNotEmpty()) { Text("Deshacer") }
                            TextButton(onClick = { planPx.clear(); marking = false }) { Text("Cancelar") }
                        }
                    }
                    comparison == null -> OutlinedButton(
                        onClick = { planPx.clear(); marking = true }, enabled = imported,
                        modifier = Modifier.fillMaxWidth().testTag("plan_mark_start"),
                    ) { Text("Marcar H1 a H$n en el plano") }
                    else -> {
                        PlanErrorResult(comparison)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                // Pone la caminata sobre el plano con el mejor giro y traslado (para verla encima)
                                val bb = b ?: return@OutlinedButton
                                val al = ScaledMap.alignment(comparison, mpp ?: return@OutlinedButton, bb.width, bb.height)
                                rotation = al.rotationDeg; shiftX = al.shiftX; shiftY = al.shiftY
                            }, modifier = Modifier.testTag("plan_align")) { Text("Alinear") }
                            TextButton(onClick = { planPx.clear(); marking = true }) { Text("Volver a marcar") }
                        }
                    }
                }
            }

            HorizontalDivider()
            Text("Hitos y linderos", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            BoundarySketch(vertices, focusedSide, Modifier.fillMaxWidth().height(200.dp))
            HitoTable(vertices)
            ScaledMap.linderos(vertices, mapScale).forEach { l ->
                LinderoRow(
                    l, mapScale, showPaper = imported, highlighted = focusedSide == l.from,
                    neighbor = neighbors.getOrElse(l.from) { "" },
                    onNeighbor = { if (l.from < neighbors.size) neighbors[l.from] = it },
                    onFocus = { focused -> focusedSide = if (focused) l.from else focusedSide?.takeIf { it != l.from } },
                )
            }
        }
    }
}

/** Paso numerado: círculo petróleo (✔ si ya se hizo) y su contenido; atenuado mientras no se puede usar. */
@Composable
private fun Step(number: Int, title: String, done: Boolean, enabled: Boolean, content: @Composable () -> Unit) {
    Row(Modifier.alpha(if (enabled) 1f else 0.45f)) {
        val color = MetrikColors.Petrol
        Box(
            Modifier.size(28.dp).background(if (enabled) color else Color.Transparent, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (done) Icon(Icons.Filled.Check, null, Modifier.size(18.dp), tint = Color.White)
            else Text("$number", color = if (enabled) Color.White else color, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.padding(start = 10.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, Modifier.padding(top = 4.dp), fontWeight = FontWeight.SemiBold)
            content()
        }
    }
}

/** El plano importado con la medición encima, a su tamaño real; se arrastra y gira con dos dedos. */
@Composable
private fun AlignCanvas(
    b: Bitmap, vertices: List<Point>, center: Point, mpp: Double, shiftX: Float, shiftY: Float, rotation: Float,
    marking: Boolean, planPx: List<Point>,
    onGesture: (Float, Float, Float) -> Unit,
    onTapImage: (Point) -> Unit,
) {
    val image = remember(b) { b.asImageBitmap() }
    val measurer = rememberTextMeasurer()
    Card(Modifier.fillMaxWidth().height(360.dp)) {
        Canvas(
            Modifier.fillMaxWidth().height(360.dp).testTag("reference_canvas").pointerInput(b, marking) {
                val v = min(size.width / b.width.toFloat(), size.height / b.height.toFloat())
                val ox = (size.width - b.width * v) / 2
                val oy = (size.height - b.height * v) / 2
                if (marking) {
                    // Marcando las esquinas del plano: cada toque es una esquina (en píxeles de la imagen)
                    detectTapGestures { tap -> onTapImage(Point(((tap.x - ox) / v).toDouble(), ((tap.y - oy) / v).toDouble())) }
                } else {
                    detectTransformGestures { _, pan, _, rot ->
                        onGesture(pan.x / v, pan.y / v, rot) // en pantalla y crece hacia abajo: el giro se invierte
                    }
                }
            },
        ) {
            val v = min(size.width / b.width, size.height / b.height)
            val ox = (size.width - b.width * v) / 2
            val oy = (size.height - b.height * v) / 2
            drawImage(image, dstOffset = IntOffset(ox.toInt(), oy.toInt()), dstSize = IntSize((b.width * v).toInt(), (b.height * v).toInt()), alpha = 0.85f)
            val centerPx = Point(b.width / 2.0 + shiftX, b.height / 2.0 + shiftY)
            val pts = vertices.map {
                val q = ScaledMap.toImage(it, center, Math.toRadians(rotation.toDouble()), mpp, centerPx)
                Offset(ox + q.x.toFloat() * v, oy + q.y.toFloat() * v)
            }
            val path = Path().apply { moveTo(pts[0].x, pts[0].y); pts.drop(1).forEach { lineTo(it.x, it.y) }; close() }
            drawPath(path, MetrikColors.Petrol.copy(alpha = 0.18f))
            drawPath(path, MetrikColors.Corner, style = Stroke(width = 5f))
            hitos(measurer, pts)
            // Esquinas del plano marcadas: ámbar, numeradas como el hito que les corresponde
            val marks = planPx.map { Offset(ox + it.x.toFloat() * v, oy + it.y.toFloat() * v) }
            marks.zipWithNext().forEach { (a, c) -> drawLine(MetrikColors.Amber, a, c, 4f, StrokeCap.Round) }
            if (marks.size == vertices.size) drawLine(MetrikColors.Amber, marks.last(), marks.first(), 4f, StrokeCap.Round)
            marks.forEachIndexed { i, p ->
                drawCircle(MetrikColors.Amber, 11.dp.toPx(), p)
                val t = measurer.measure("${i + 1}", TextStyle(fontSize = 11.sp, color = Color(0xFF2B1D00), fontWeight = FontWeight.Bold))
                drawText(t, topLeft = Offset(p.x - t.size.width / 2, p.y - t.size.height / 2))
            }
        }
    }
}

/** Meta de error del área (la misma de la validación de terrenos del backend). */
private const val TARGET_ERROR_PCT = 5.0

/** Resultado: área y perímetro medidos vs. plano con su error, y el error de cada hito. */
@Composable
private fun PlanErrorResult(c: PlanComparison) {
    Column(Modifier.fillMaxWidth().testTag("plan_error_result"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        ErrorRow("Área", "${c.measuredAreaM2.m2txt()} vs ${c.planAreaM2.m2txt()}", c.areaErrorPct)
        ErrorRow("Perímetro", "${c.measuredPerimeterM.m()} vs ${c.planPerimeterM.m()}", c.perimeterErrorPct)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Error medio por hito", Modifier.weight(1f))
            Text(c.vertexMaeM.m(), fontWeight = FontWeight.Bold)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            c.vertexErrorsM.forEachIndexed { i, e ->
                val worst = e == c.maxVertexErrorM && c.vertexErrorsM.size > 1
                Text(
                    "H${i + 1} ${e.m()}",
                    Modifier.background(
                        if (worst) MetrikColors.Warn.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant,
                        RoundedCornerShape(50),
                    ).padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun ErrorRow(label: String, values: String, errorPct: Double) {
    val ok = errorPct <= TARGET_ERROR_PCT
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, fontWeight = FontWeight.SemiBold)
            Text(values, style = MaterialTheme.typography.bodySmall)
        }
        Text(
            String.format(Locale.US, "%.1f %%", errorPct),
            Modifier.background((if (ok) MetrikColors.Ok else MetrikColors.Warn).copy(alpha = if (ok) 0.18f else 0.45f), RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            color = if (ok) MetrikColors.Ok else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold,
        )
    }
}

private fun Double.m2txt(): String = String.format(Locale.US, "%.2f m²", this)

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
