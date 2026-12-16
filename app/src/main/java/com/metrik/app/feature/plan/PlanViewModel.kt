package com.metrik.app.feature.plan

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrik.app.core.geometry.Geometry
import com.metrik.app.core.geometry.PolygonAnalysis
import com.metrik.app.core.geometry.Scale
import com.metrik.app.data.remote.ImportedPlanDto
import com.metrik.app.data.remote.MlAnalysisDto
import com.metrik.app.data.remote.userMessage
import com.metrik.app.data.repository.DxfComparisonStore
import com.metrik.app.data.repository.DxfStage
import com.metrik.app.data.repository.InMemoryDxfComparisonStore
import com.metrik.app.data.repository.PlanRepository
import com.metrik.app.data.repository.SavedDxfComparison
import com.metrik.app.data.repository.SurveyRepository
import com.metrik.app.domain.LocalSurvey
import com.metrik.app.domain.SurveyMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.Normalizer

data class PlanUiState(
    val survey: LocalSurvey? = null,
    val analysis: PolygonAnalysis? = null,
    val scale: Int = 50,
    val busy: Boolean = false,
    val ml: MlAnalysisDto? = null,
    val pointA: Int = 0,
    val pointB: Int = 2,
    val message: String? = null,
    val error: String? = null,
    val dxf: DxfUiState = DxfUiState(),
)

/**
 * Plano oficial DXF importado y su comparación con el recorrido.
 * [saved]: la comparación actual ya está guardada en el celular (o no hay nada que guardar).
 */
data class DxfUiState(
    val fileName: String? = null,
    val plan: ImportedPlanDto? = null,
    val units: String? = null,
    val manualStart: Int? = null,
    val reversed: Boolean = false,
    val importing: Boolean = false,
    val error: String? = null,
    val saved: Boolean = true,
    /** Hay bytes del archivo en memoria: se puede volver a leer con otra unidad. */
    val canChangeUnits: Boolean = false,
) {
    /** Si se sale ahora se pierde algo: una importación en curso o una comparación sin guardar. */
    val hasUnsavedWork: Boolean get() = importing || (plan != null && !saved)
}

/** Plano a escala, exportación DXF y análisis ML de un recorrido guardado (RF-04, RF-07, RF-10, RF-12, RF-15). */
class PlanViewModel(
    private val localId: Long,
    private val surveys: SurveyRepository,
    private val plans: PlanRepository,
    private val dxfStore: DxfComparisonStore = InMemoryDxfComparisonStore(),
    private val saveFile: suspend (fileName: String, bytes: ByteArray) -> String,
) : ViewModel() {
    private val _state = MutableStateFlow(PlanUiState())
    val state: StateFlow<PlanUiState> = _state

    init { load(); restoreDxf() }

    /** Archivo DXF elegido (en memoria, para volver a leerlo con otra unidad) y la importación en curso. */
    private var dxfFile: Pair<String, ByteArray>? = null
    private var importJob: Job? = null

    fun load() = viewModelScope.launch {
        var s = surveys.getLocal(localId) ?: run { _state.update { it.copy(error = "Recorrido no encontrado") }; return@launch }
        // Copias antiguas guardadas sin vértices: se reparan descargando el detalle del servidor.
        val rid = s.remoteId
        if (s.vertices.size < 3 && rid != null) {
            runCatching { surveys.downloadRemote(s.projectId, rid, s.id) }
                .onSuccess { s = surveys.getLocal(localId) ?: s }
                .onFailure { t -> _state.update { it.copy(error = "Este plano no tiene vértices y no se pudo descargar: ${t.userMessage()}") } }
        }
        val a = runCatching { Geometry.analyze(s.vertices) }.getOrNull()
        _state.update { it.copy(survey = s, analysis = a, scale = s.scaleDenominator, pointB = minOf(2, (a?.vertices?.size ?: 1) - 1)) }
    }

    fun setScale(d: Int) = _state.update { it.copy(scale = Scale.validate(d)) }

    fun setPoints(a: Int, b: Int) = _state.update { it.copy(pointA = a, pointB = b) }

    /** Esquina de partida. Si es la misma que la de llegada se intercambian (nunca queda una distancia 0). */
    fun setFrom(i: Int) = _state.update { s -> if (i == s.pointB) s.copy(pointA = i, pointB = s.pointA) else s.copy(pointA = i) }

    /** Esquina de llegada. Si es la misma que la de partida se intercambian. */
    fun setTo(i: Int) = _state.update { s -> if (i == s.pointA) s.copy(pointA = s.pointB, pointB = i) else s.copy(pointB = i) }

    /** Medidas de cada muro en el papel (mm) según la escala elegida. */
    fun paperMm(): List<Double> {
        val s = _state.value
        return s.analysis?.wallLengthsM?.map { Scale.toPaperMm(it, s.scale) }.orEmpty()
    }

    fun sync() = runBusy { ensureSynced(); _state.update { it.copy(message = "Recorrido sincronizado con el servidor") } }

    fun exportDxf() = runBusy {
        val remoteId = ensureSynced()
        val s = _state.value
        val bytes = plans.exportDxf(remoteId, s.scale)
        val where = saveFile(dxfFileName(s.survey?.name ?: "plano", s.scale), bytes)
        _state.update { it.copy(message = "DXF guardado en $where") }
    }

    /**
     * DXF del trazo sin suavizar ([DxfStage.RAW]) o superpuesto al plano ([DxfStage.COMPARE]) para la validación
     * experimental: el servidor guarda el trazo crudo, así que primero se sincroniza el recorrido.
     */
    fun exportDxfStage(stage: DxfStage) = runBusy {
        val remoteId = ensureSynced()
        val s = _state.value
        val bytes = plans.exportDxf(remoteId, s.scale, stage)
        val where = saveFile(dxfFileName(s.survey?.name ?: "plano", s.scale, stage), bytes)
        val what = when (stage) {
            DxfStage.SMOOTHED -> "DXF"
            DxfStage.RAW -> "DXF sin suavizar"
            DxfStage.COMPARE -> "DXF comparativo (suavizado + crudo)"
        }
        _state.update { it.copy(message = "$what guardado en $where") }
    }

    /** Informe técnico en PDF (CU-10): lo genera el servidor, así que primero se sincroniza el recorrido. */
    fun exportReport() = runBusy {
        val remoteId = ensureSynced()
        val bytes = plans.reportPdf(remoteId)
        val where = saveFile(reportFileName(_state.value.survey?.name ?: "plano"), bytes)
        _state.update { it.copy(message = "Informe técnico guardado en $where") }
    }

    fun analyzeMl() = runBusy {
        if (_state.value.survey?.mode != SurveyMode.INTERIOR) error("El análisis ML aplica a recorridos interiores")
        val remoteId = ensureSynced()
        _state.update { it.copy(ml = plans.ml(remoteId)) }
    }

    private fun updateDxf(f: (DxfUiState) -> DxfUiState) = _state.update { it.copy(dxf = f(it.dxf)) }

    private fun restoreDxf() = viewModelScope.launch {
        val saved = runCatching { dxfStore.load(localId) }.getOrNull() ?: return@launch
        if (_state.value.dxf.plan != null || _state.value.dxf.importing) return@launch // ya se importó otro
        updateDxf {
            DxfUiState(
                fileName = saved.fileName, plan = saved.plan, units = saved.plan.units,
                manualStart = saved.manualStart, reversed = saved.reversed, saved = true,
            )
        }
    }

    /**
     * Plano oficial en DXF (LibreCAD/AutoCAD): lo lee el backend y devuelve el contorno anclado en su punto de partida.
     * Se puede cancelar con [cancelDxfImport]; si había un plano antes, se conserva hasta que llegue el nuevo.
     */
    fun importDxf(fileName: String, bytes: ByteArray, units: String? = null) {
        if (!fileName.lowercase().endsWith(".dxf")) {
            updateDxf { it.copy(error = "El plano debe estar en formato DXF (LibreCAD o AutoCAD)") }
            return
        }
        dxfFile = fileName to bytes
        importJob?.cancel()
        updateDxf { it.copy(importing = true, error = null) }
        importJob = viewModelScope.launch {
            try {
                val plan = plans.importDxf(bytes, fileName, units)
                updateDxf {
                    it.copy(
                        fileName = fileName, plan = plan, units = units ?: plan.units, manualStart = null,
                        reversed = false, importing = false, saved = false, canChangeUnits = true,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                updateDxf { it.copy(importing = false, error = t.userMessage()) }
            }
        }
    }

    /** Vuelve a leer el mismo archivo forzando la unidad (cuando el DXF no la declara). */
    fun setDxfUnits(units: String) {
        val f = dxfFile ?: return
        importDxf(f.first, f.second, units)
    }

    /** Detiene la lectura del plano. El plano anterior (si lo había) queda como estaba. */
    fun cancelDxfImport() {
        if (!_state.value.dxf.importing) return
        importJob?.cancel()
        importJob = null
        updateDxf { it.copy(importing = false) }
        _state.update { it.copy(message = "Importación cancelada") }
    }

    /** Esquina del plano donde empezó el recorrido y sentido; null = automático. */
    fun setDxfStart(start: Int?, reversed: Boolean) =
        updateDxf { if (it.manualStart == start && it.reversed == reversed) it else it.copy(manualStart = start, reversed = reversed, saved = false) }

    /** Guarda el plano importado y la esquina elegida en el celular: al volver a abrir el plano sigue la comparación. */
    fun saveDxfComparison(onSaved: () -> Unit = {}) {
        val d = _state.value.dxf
        val plan = d.plan ?: return
        viewModelScope.launch {
            try {
                dxfStore.save(localId, SavedDxfComparison(d.fileName ?: "plano.dxf", plan, d.manualStart, d.reversed))
                updateDxf { it.copy(saved = true) }
                _state.update { it.copy(message = "Comparación guardada") }
                onSaved()
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                updateDxf { it.copy(error = "No se pudo guardar la comparación: ${t.message}") }
            }
        }
    }

    /** Quita el plano importado y borra la comparación guardada de este recorrido. */
    fun removeDxf() {
        importJob?.cancel()
        importJob = null
        dxfFile = null
        _state.update { it.copy(dxf = DxfUiState(), message = "Plano DXF quitado") }
        viewModelScope.launch { runCatching { dxfStore.delete(localId) } }
    }

    fun consumeMessage() = _state.update { it.copy(message = null) }

    fun rename(name: String) = runBusy {
        surveys.rename(localId, name)
        _state.update { it.copy(survey = surveys.getLocal(localId), message = "Nombre actualizado") }
    }

    private suspend fun ensureSynced(): Int {
        val current = _state.value.survey ?: error("Recorrido no cargado")
        val synced = if (current.synced) current else surveys.sync(current.id)
        _state.update { it.copy(survey = synced) }
        return requireNotNull(synced.remoteId)
    }

    private fun runBusy(block: suspend () -> Unit) {
        _state.update { it.copy(busy = true, error = null) }
        viewModelScope.launch {
            runCatching { block() }.onFailure { t -> android.util.Log.w("MetrikPlan", "operación fallida", t); _state.update { it.copy(error = t.userMessage()) } }
            _state.update { it.copy(busy = false) }
        }
    }

    companion object {
        /** Camino «por los ejes» (Manhattan) de [a] a [b]: primero al este u oeste, luego al norte o sur. */
        fun axisPath(a: com.metrik.app.core.geometry.Point, b: com.metrik.app.core.geometry.Point) =
            listOf(a, com.metrik.app.core.geometry.Point(b.x, a.y), b)

        fun dxfFileName(name: String, scale: Int, stage: DxfStage = DxfStage.SMOOTHED) =
            "metrik_${slug(name)}_1-$scale${stage.suffix}.dxf"

        fun reportFileName(name: String) = "metrik_informe_${slug(name)}.pdf"

        /** Nombre seguro para archivo: sin tildes ni símbolos ("Aula Ñandú 2" → "aula_nandu_2"). */
        private fun slug(name: String): String {
            val ascii = Normalizer.normalize(name, Normalizer.Form.NFD).replace(Regex("\\p{M}"), "")
            return ascii.replace(Regex("[^A-Za-z0-9]+"), "_").trim('_').lowercase().ifBlank { "plano" }
        }
    }
}

/** Tipo MIME según la extensión del archivo que se guarda en Descargas. */
fun mimeTypeFor(fileName: String): String = when (fileName.substringAfterLast('.', "").lowercase()) {
    "pdf" -> "application/pdf"
    "csv" -> "text/csv"
    else -> "application/dxf"
}

/**
 * Abre el selector de apps para el archivo exportado ("Abrir con / Compartir"): así el DXF se abre
 * en una app CAD o se envía a la PC para AutoCAD/LibreCAD. Android cataloga la extensión .dxf como
 * imagen (image/vnd.dxf) y desde Descargas intenta abrirla con la galería; aquí se declara su tipo real.
 */
suspend fun shareExport(
    context: Context,
    fileName: String,
    bytes: ByteArray,
    mimeType: String,
    uriFor: (File) -> android.net.Uri = {
        androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", it)
    },
) {
    val file = withContext(Dispatchers.IO) {
        File(context.cacheDir, "exports").apply { mkdirs() }.let { File(it, fileName).apply { writeBytes(bytes) } }
    }
    val uri = uriFor(file)
    val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(android.content.Intent.EXTRA_STREAM, uri)
        putExtra(android.content.Intent.EXTRA_SUBJECT, fileName)
        clipData = android.content.ClipData.newRawUri(fileName, uri)
        addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val view = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
        setDataAndType(uri, mimeType)
        addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = android.content.Intent.createChooser(send, "Abrir o enviar $fileName").apply {
        putExtra(android.content.Intent.EXTRA_INITIAL_INTENTS, arrayOf(view))
        if (context !is android.app.Activity) addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    withContext(Dispatchers.Main.immediate) { context.startActivity(chooser) }
}

/** Guarda el archivo exportado en Descargas y abre el selector para abrirlo o enviarlo. */
suspend fun saveAndShare(context: Context, fileName: String, bytes: ByteArray): String {
    val mime = mimeTypeFor(fileName)
    val where = saveToDownloads(context, fileName, bytes, mime)
    // Si no hay app para abrirlo, el archivo igual queda en Descargas.
    try { shareExport(context, fileName, bytes, mime) } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (_: Exception) {}
    return where
}

/** Guarda un archivo (DXF o diagnóstico) en Descargas (Android 10+) o en la carpeta de la app (versiones anteriores). */
suspend fun saveToDownloads(
    context: Context,
    fileName: String,
    bytes: ByteArray,
    mimeType: String = "application/dxf",
): String = withContext(Dispatchers.IO) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, mimeType)
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/MetriK")
        }
        val uri = requireNotNull(context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values))
        context.contentResolver.openOutputStream(uri).use { requireNotNull(it).write(bytes) }
        "Descargas/MetriK/$fileName"
    } else {
        val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "MetriK").apply { mkdirs() }
        File(dir, fileName).writeBytes(bytes)
        "${dir.absolutePath}/$fileName"
    }
}
