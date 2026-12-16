package com.metrik.app.data.repository

import com.metrik.app.data.remote.ApiClient
import com.metrik.app.data.remote.CalibrationDto
import com.metrik.app.data.remote.GpsReferenceDto
import com.metrik.app.data.remote.GpsReferenceInDto
import com.metrik.app.data.remote.ImportedPlanDto
import com.metrik.app.data.remote.MlAnalysisDto
import com.metrik.app.data.remote.ReferencesDto
import com.metrik.app.data.remote.SurveyValidationDto
import com.metrik.app.data.remote.WallReferenceDto
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Qué se dibuja en el DXF. El trazo crudo (antes del suavizado) sirve para la validación experimental:
 * medirlo en AutoCAD/LibreCAD y compararlo con el plano suavizado y con la wincha (OE3).
 * [api] es el valor del parámetro `etapa` del servidor y [suffix] lo que se agrega al nombre del archivo.
 */
enum class DxfStage(val api: String, val suffix: String) {
    SMOOTHED("suavizado", ""),
    RAW("crudo", "_crudo"),
    COMPARE("comparar", "_comparar"),
}

/** Funciones del plano que requieren el backend: DXF, análisis ML e informe técnico (RF-04, RF-12, RF-15, RF-28). */
interface PlanRepository {
    suspend fun exportDxf(remoteId: Int, scale: Int): ByteArray
    /** DXF de una etapa del procesamiento (ver [DxfStage]). */
    suspend fun exportDxf(remoteId: Int, scale: Int, stage: DxfStage): ByteArray =
        if (stage == DxfStage.SMOOTHED) exportDxf(remoteId, scale) else throw UnsupportedOperationException()
    suspend fun ml(remoteId: Int): MlAnalysisDto
    /** Informe técnico de la medición en PDF (CU-10). */
    suspend fun reportPdf(remoteId: Int): ByteArray
    /** Plano oficial en DXF de LibreCAD/AutoCAD; [units] fuerza la unidad del dibujo si el archivo no la trae. */
    suspend fun importDxf(bytes: ByteArray, fileName: String, units: String? = null): ImportedPlanDto =
        throw UnsupportedOperationException()
}

class DefaultPlanRepository(private val api: ApiClient) : PlanRepository {
    // bytes() lee la red: debe hacerse fuera del hilo principal (NetworkOnMainThreadException en el celular).
    private suspend fun leer(body: okhttp3.ResponseBody): ByteArray = withContext(Dispatchers.IO) { body.bytes() }

    override suspend fun exportDxf(remoteId: Int, scale: Int): ByteArray = leer(api.api().exportDxf(remoteId, scale))
    override suspend fun exportDxf(remoteId: Int, scale: Int, stage: DxfStage): ByteArray =
        leer(api.api().exportDxf(remoteId, scale, stage.api.takeIf { stage != DxfStage.SMOOTHED }))
    override suspend fun ml(remoteId: Int): MlAnalysisDto = api.api().ml(remoteId)
    override suspend fun reportPdf(remoteId: Int): ByteArray = leer(api.api().reportPdf(remoteId))
    override suspend fun importDxf(bytes: ByteArray, fileName: String, units: String?): ImportedPlanDto {
        val body = bytes.toRequestBody("application/dxf".toMediaType())
        return api.api().importDxf(MultipartBody.Part.createFormData("file", fileName, body), units)
    }
}

/** Medidas reales con wincha y margen de error (RF-13, RF-14). */
interface ValidationRepository {
    suspend fun submit(remoteId: Int, readings: Map<Int, List<Double>>, realAreaM2: Double?): SurveyValidationDto

    /** Reporte guardado; null si todavía no se registraron medidas con wincha. */
    suspend fun get(remoteId: Int): SurveyValidationDto? = null

    /** Terrenos GPS: referencia externa (cancha oficial, catastro, satelital, tramo base, RTK). */
    suspend fun submitGpsReference(remoteId: Int, type: String, realAreaM2: Double?, realPerimeterM: Double?): GpsReferenceDto =
        throw UnsupportedOperationException()
}

class DefaultValidationRepository(private val api: ApiClient) : ValidationRepository {
    override suspend fun submitGpsReference(remoteId: Int, type: String, realAreaM2: Double?, realPerimeterM: Double?) =
        api.api().putGpsReference(remoteId, GpsReferenceInDto(type, realAreaM2, realPerimeterM))

    override suspend fun get(remoteId: Int): SurveyValidationDto? = try {
        api.api().validation(remoteId)
    } catch (e: retrofit2.HttpException) {
        if (e.code() == 409) null else throw e
    }

    override suspend fun submit(remoteId: Int, readings: Map<Int, List<Double>>, realAreaM2: Double?) =
        api.api().putReferences(
            remoteId,
            ReferencesDto(
                walls = readings.toSortedMap().map { (i, r) -> WallReferenceDto(i, r) },
                realAreaM2 = realAreaM2,
            ),
        )
}

/** Calibraciones de sensores hechas en la app (se guardan también en el servidor). */
interface CalibrationRepository {
    suspend fun save(kind: String, params: Map<String, Double>)
}

class DefaultCalibrationRepository(private val api: ApiClient) : CalibrationRepository {
    override suspend fun save(kind: String, params: Map<String, Double>) {
        api.api().saveCalibration(CalibrationDto(kind, android.os.Build.MODEL, params))
    }
}
