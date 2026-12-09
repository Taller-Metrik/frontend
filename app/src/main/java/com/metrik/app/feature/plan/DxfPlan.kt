package com.metrik.app.feature.plan

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrik.app.core.geometry.Geometry
import com.metrik.app.core.geometry.Point
import com.metrik.app.data.remote.ImportedPlanDto
import com.metrik.app.ui.components.m
import com.metrik.app.ui.theme.MetrikColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Recorrido frente al plano oficial importado en DXF (LibreCAD/AutoCAD), **anclados en el punto de partida**.
 *
 * Indicación del profesor: el plano importado tiene que tener las medidas oficiales y su punto de partida tiene que
 * coincidir con el del recorrido (antes la imagen aparecía corrida y había que arrastrarla a mano). Aquí H1 del recorrido
 * se pone en la esquina de partida del plano y solo se busca el giro alrededor de ese punto (la escala no cambia).
 *
 * [walkOnPlan]: el recorrido ya puesto sobre el plano (metros, H1 = (0, 0)).
 * [vertexErrorsM]: distancia de cada esquina recorrida a su esquina del plano (vacío si no tienen el mismo número).
 */
data class DxfComparison(
    val plan: List<Point>,
    val walkOnPlan: List<Point>,
    val planStart: Int,
    val reversed: Boolean,
    val rotationDeg: Double,
    val planAreaM2: Double,
    val planPerimeterM: Double,
    val measuredAreaM2: Double,
    val measuredPerimeterM: Double,
    val areaErrorPct: Double,
    val perimeterErrorPct: Double,
    val vertexErrorsM: List<Double>,
    val vertexMaeM: Double,
)

object DxfPlan {
    /** Unidades que se pueden forzar cuando el DXF no las declara (LibreCAD guarda mm por defecto). */
    val UNITS = listOf("mm", "cm", "m")

    /**
     * Compara el recorrido [walked] con el plano [plan] (metros). Si [start] es null se busca la esquina del plano que
     * corresponde a H1 y el sentido (el de menor error); si no, se usa esa esquina y [reversed].
     */
    fun compare(walked: List<Point>, plan: List<Point>, start: Int? = null, reversed: Boolean = false): DxfComparison {
        require(walked.size >= 3 && plan.size >= 3) { "Se necesitan al menos 3 esquinas" }
        if (start != null || walked.size != plan.size) return anchored(walked, plan, start ?: 0, reversed)
        return plan.indices.flatMap { s -> listOf(false, true).map { r -> anchored(walked, plan, s, r) } }
            .minBy { c -> c.vertexErrorsM.sumOf { it * it } }
    }

    /** El plano reordenado para empezar en [start] (en sentido inverso si [reversed]) y con esa esquina en (0, 0). */
    fun reorder(plan: List<Point>, start: Int, reversed: Boolean): List<Point> {
        val n = plan.size
        val idx = (0 until n).map { k -> ((if (reversed) start - k else start + k) % n + n) % n }
        val o = plan[idx[0]]
        return idx.map { Point(plan[it].x - o.x, plan[it].y - o.y) }
    }

    private fun anchored(walked: List<Point>, rawPlan: List<Point>, start: Int, reversed: Boolean): DxfComparison {
        val plan = reorder(rawPlan, start % rawPlan.size, reversed)
        val w0 = walked[0]
        val a = walked.map { Point(it.x - w0.x, it.y - w0.y) }
        val theta = if (a.size == plan.size) {
            // Giro de mínimos cuadrados alrededor del punto de partida (fijo en el origen)
            var dot = 0.0
            var cross = 0.0
            a.zip(plan).forEach { (p, q) -> dot += p.x * q.x + p.y * q.y; cross += p.x * q.y - p.y * q.x }
            atan2(cross, dot)
        } else {
            // Sin correspondencia de esquinas: se alinea el primer muro
            atan2(plan[1].y, plan[1].x) - atan2(a[1].y, a[1].x)
        }
        val rotated = a.map { Point(it.x * cos(theta) - it.y * sin(theta), it.x * sin(theta) + it.y * cos(theta)) }
        val errors = if (rotated.size == plan.size) rotated.zip(plan).map { (p, q) -> hypot(p.x - q.x, p.y - q.y) } else emptyList()
        val m = Geometry.analyze(walked)
        val r = Geometry.analyze(plan)
        return DxfComparison(
            plan = plan, walkOnPlan = rotated, planStart = start % rawPlan.size, reversed = reversed,
            rotationDeg = Math.toDegrees(theta).let { ((it + 180) % 360 + 360) % 360 - 180 },
            planAreaM2 = r.areaM2, planPerimeterM = r.perimeterM,
            measuredAreaM2 = m.areaM2, measuredPerimeterM = m.perimeterM,
            areaErrorPct = 100 * abs(m.areaM2 - r.areaM2) / r.areaM2,
            perimeterErrorPct = 100 * abs(m.perimeterM - r.perimeterM) / r.perimeterM,
            vertexErrorsM = errors,
            vertexMaeM = if (errors.size > 1) errors.drop(1).average() else 0.0, // H1 es el ancla: su error es 0
        )
    }

    fun toPoints(dto: ImportedPlanDto): List<Point> = dto.vertices.map { Point(it[0], it[1]) }
}

/** Meta de error (la misma de la validación del backend). */
private const val TARGET_ERROR_PCT = 5.0

/**
 * Tarjeta «Plano oficial (DXF)»: importa el plano de LibreCAD/AutoCAD por el backend, lo dibuja con el recorrido encima
 * anclados en el punto de partida y muestra el error de área, perímetro y de cada esquina. El estado vive en
 * [PlanViewModel] ([DxfUiState]): la importación se puede cancelar y la comparación se guarda en el celular.
 */
@Composable
fun DxfPlanCard(
    vertices: List<Point>,
    dxf: DxfUiState,
    onImport: (fileName: String, bytes: ByteArray) -> Unit,
    onUnits: (String) -> Unit,
    onCancel: () -> Unit,
    onStart: (start: Int?, reversed: Boolean) -> Unit,
    onSave: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (vertices.size < 3) return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var openError by remember { mutableStateOf<String?>(null) }
    var confirmRemove by remember { mutableStateOf(false) }

    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val f = withContext(Dispatchers.IO) {
                runCatching {
                    val name = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                        ?.use { c -> if (c.moveToFirst()) c.getString(0) else null } ?: "plano.dxf"
                    context.contentResolver.openInputStream(uri)?.use { name to it.readBytes() }
                }.getOrNull()
            }
            if (f == null) { openError = "No se pudo abrir el archivo"; return@launch }
            openError = null
            onImport(f.first, f.second)
        }
    }

    if (confirmRemove) {
        AlertDialog(
            onDismissRequest = { confirmRemove = false },
            title = { Text("¿Quitar el plano DXF?") },
            text = { Text("Se borrará el plano importado y la comparación guardada de este recorrido.") },
            confirmButton = {
                TextButton(onClick = { confirmRemove = false; onRemove() }, modifier = Modifier.testTag("dxf_remove_confirm")) {
                    Text("Quitar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmRemove = false }) { Text("No") } },
        )
    }

    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Map, null, tint = MaterialTheme.colorScheme.primary)
                Text("Plano oficial (DXF)", Modifier.padding(start = 8.dp).weight(1f),
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                if (dxf.plan != null && !dxf.importing) {
                    Text(
                        if (dxf.saved) "Guardada" else "Sin guardar",
                        Modifier.background(
                            (if (dxf.saved) MetrikColors.Ok else MetrikColors.Warn).copy(alpha = 0.25f), RoundedCornerShape(50),
                        ).padding(horizontal = 8.dp, vertical = 2.dp).testTag("dxf_saved_badge"),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
            Text(
                "Importa el plano de LibreCAD o AutoCAD con sus medidas oficiales. Se pone sobre el recorrido desde el " +
                    "punto de partida (H1) para medir el error.",
                style = MaterialTheme.typography.bodySmall,
            )
            if (dxf.importing) {
                // Leyendo el plano en el servidor: se puede cancelar
                LinearProgressIndicator(Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Leyendo el plano…", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(onClick = onCancel, modifier = Modifier.testTag("dxf_cancel")) {
                        Icon(Icons.Filled.Close, null); Spacer(Modifier.width(4.dp)); Text("Cancelar importación")
                    }
                }
            } else {
                OutlinedButton(
                    onClick = { pick.launch(arrayOf("application/dxf", "image/vnd.dxf", "application/octet-stream", "*/*")) },
                    modifier = Modifier.fillMaxWidth().testTag("dxf_import"),
                ) {
                    Icon(Icons.Filled.Map, null); Spacer(Modifier.width(6.dp))
                    Text(if (dxf.plan == null) "Importar plano DXF" else "Cambiar plano DXF")
                }
            }
            (openError ?: dxf.error)?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("dxf_error")) }

            val plan = dxf.plan ?: return@Column
            Text(
                (dxf.fileName?.let { "$it · " } ?: "") + "Capa «${plan.layer}» · unidades ${plan.units}" +
                    if (plan.unitsAssumed) " (el archivo no las indica)" else "",
                style = MaterialTheme.typography.bodySmall,
            )
            if (plan.unitsAssumed && dxf.canChangeUnits) {
                Text("¿En qué unidades está dibujado?", fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DxfPlan.UNITS.forEach { u ->
                        FilterChip((dxf.units ?: "m") == u, { onUnits(u) }, { Text(u) }, enabled = !dxf.importing)
                    }
                }
            }

            val c = remember(plan, vertices, dxf.manualStart, dxf.reversed) {
                runCatching { DxfPlan.compare(vertices, DxfPlan.toPoints(plan), dxf.manualStart, dxf.reversed) }.getOrNull()
            } ?: return@Column
            OverlayCanvas(c)
            Text(
                "Punto de partida: esquina ${c.planStart + 1} del plano" + if (c.reversed) " · sentido inverso" else "",
                style = MaterialTheme.typography.bodySmall,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { onStart((c.planStart + 1) % c.plan.size, c.reversed) },
                    modifier = Modifier.testTag("dxf_next_start")) { Text("Otra esquina") }
                TextButton(onClick = { onStart(c.planStart, !c.reversed) }) { Text("Invertir sentido") }
                if (dxf.manualStart != null) TextButton(onClick = { onStart(null, false) }) { Text("Automático") }
            }
            DxfResult(c)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { confirmRemove = true }, enabled = !dxf.importing,
                    modifier = Modifier.weight(1f).testTag("dxf_remove"),
                ) { Icon(Icons.Filled.Delete, null); Spacer(Modifier.width(4.dp)); Text("Quitar plano") }
                Button(
                    onClick = onSave, enabled = !dxf.importing && !dxf.saved,
                    modifier = Modifier.weight(1f).testTag("dxf_save"),
                ) { Icon(Icons.Filled.Save, null); Spacer(Modifier.width(4.dp)); Text(if (dxf.saved) "Guardada" else "Guardar comparación") }
            }
        }
    }
}

/**
 * Diálogo al salir del plano con trabajo sin guardar (importación en curso o comparación sin guardar):
 * «¿En verdad quieres salir? Se borrará…». Ofrece guardar antes de salir.
 */
@Composable
fun LeavePlanDialog(
    dxf: DxfUiState,
    onSaveAndLeave: () -> Unit,
    onLeave: () -> Unit,
    onStay: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onStay,
        modifier = Modifier.testTag("leave_dialog"),
        title = { Text("¿En verdad quieres salir?") },
        text = {
            Text(
                if (dxf.plan == null || dxf.saved) "Se está importando el plano DXF. Si sales se cancela la importación y se pierde."
                else "La comparación con el plano DXF no está guardada. Si sales se borrará el plano importado y la comparación.",
            )
        },
        confirmButton = {
            Column(horizontalAlignment = Alignment.End) {
                if (dxf.plan != null && !dxf.saved) {
                    TextButton(onClick = onSaveAndLeave, modifier = Modifier.testTag("leave_save")) { Text("Guardar y salir") }
                }
                TextButton(onClick = onLeave, modifier = Modifier.testTag("leave_discard")) {
                    Text("Salir y borrar", color = MaterialTheme.colorScheme.error)
                }
                TextButton(onClick = onStay, modifier = Modifier.testTag("leave_stay")) { Text("Quedarme") }
            }
        },
    )
}

/** Plano oficial (ámbar) y recorrido (petróleo) anclados en el punto de partida, con el norte del plano arriba. */
@Composable
private fun OverlayCanvas(c: DxfComparison) {
    val outline = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(Modifier.fillMaxWidth().height(280.dp).testTag("dxf_canvas")) {
        val all = c.plan + c.walkOnPlan
        val minX = all.minOf { it.x }; val minY = all.minOf { it.y }
        val spanX = max(all.maxOf { it.x } - minX, 0.5); val spanY = max(all.maxOf { it.y } - minY, 0.5)
        val pad = 24.dp.toPx()
        val k = min((size.width - 2 * pad) / spanX, (size.height - 2 * pad) / spanY).toFloat()
        val ox = (size.width - spanX.toFloat() * k) / 2; val oy = (size.height - spanY.toFloat() * k) / 2
        fun map(p: Point) = Offset(ox + ((p.x - minX) * k).toFloat(), size.height - oy - ((p.y - minY) * k).toFloat())
        fun path(pts: List<Point>) = Path().apply {
            val o = pts.map(::map); moveTo(o[0].x, o[0].y); o.drop(1).forEach { lineTo(it.x, it.y) }; close()
        }
        drawPath(path(c.plan), MetrikColors.Amber, style = Stroke(width = 6f))
        drawPath(path(c.walkOnPlan), MetrikColors.Petrol.copy(alpha = 0.15f))
        drawPath(path(c.walkOnPlan), MetrikColors.Petrol, style = Stroke(width = 4f))
        c.walkOnPlan.forEach { drawCircle(MetrikColors.Petrol, 4.dp.toPx(), map(it)) }
        val start = map(Point(0.0, 0.0))
        drawCircle(outline, 9.dp.toPx(), start, style = Stroke(3f))
        drawCircle(MetrikColors.Corner, 5.dp.toPx(), start)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Legend(MetrikColors.Amber, "Plano oficial"); Legend(MetrikColors.Petrol, "Recorrido"); Legend(MetrikColors.Corner, "Punto de partida")
    }
}

@Composable
private fun Legend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Spacer(Modifier.width(12.dp).height(12.dp).background(color, RoundedCornerShape(3.dp)))
        Text(label, Modifier.padding(start = 4.dp), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun DxfResult(c: DxfComparison) {
    Column(Modifier.fillMaxWidth().testTag("dxf_result"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        ErrorLine("Área", String.format(Locale.US, "%.2f m² vs %.2f m²", c.measuredAreaM2, c.planAreaM2), c.areaErrorPct)
        ErrorLine("Perímetro", "${c.measuredPerimeterM.m()} vs ${c.planPerimeterM.m()}", c.perimeterErrorPct)
        if (c.vertexErrorsM.isEmpty()) {
            Text(
                "El plano tiene ${c.plan.size} esquinas y el recorrido ${c.walkOnPlan.size}: solo se comparan área y perímetro.",
                style = MaterialTheme.typography.bodySmall,
            )
        } else {
            Row(Modifier.fillMaxWidth()) {
                Text("Error medio por esquina", Modifier.weight(1f)); Text(c.vertexMaeM.m(), fontWeight = FontWeight.Bold)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                c.vertexErrorsM.forEachIndexed { i, e ->
                    Text(
                        "H${i + 1} ${e.m()}",
                        Modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun ErrorLine(label: String, values: String, errorPct: Double) {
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
            fontWeight = FontWeight.Bold,
        )
    }
}
