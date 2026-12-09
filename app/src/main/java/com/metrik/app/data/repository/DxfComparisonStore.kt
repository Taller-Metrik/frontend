package com.metrik.app.data.repository

import com.metrik.app.data.remote.ImportedPlanDto
import com.metrik.app.data.remote.MetrikJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import java.io.File

/**
 * Comparación guardada de un recorrido con su plano oficial DXF: el plano ya leído por el backend, el nombre del archivo
 * y la esquina/sentido de partida elegidos. Así, al volver a abrir el plano la comparación sigue ahí.
 */
@Serializable
data class SavedDxfComparison(
    val fileName: String,
    val plan: ImportedPlanDto,
    val manualStart: Int? = null,
    val reversed: Boolean = false,
)

/** Comparaciones con el plano DXF guardadas en el celular, una por recorrido local. */
interface DxfComparisonStore {
    suspend fun load(localSurveyId: Long): SavedDxfComparison?
    suspend fun save(localSurveyId: Long, comparison: SavedDxfComparison)
    suspend fun delete(localSurveyId: Long)
}

/** En memoria: para pruebas y cuando no hay almacenamiento. */
class InMemoryDxfComparisonStore : DxfComparisonStore {
    val saved = mutableMapOf<Long, SavedDxfComparison>()
    override suspend fun load(localSurveyId: Long) = saved[localSurveyId]
    override suspend fun save(localSurveyId: Long, comparison: SavedDxfComparison) { saved[localSurveyId] = comparison }
    override suspend fun delete(localSurveyId: Long) { saved.remove(localSurveyId) }
}

/** Un archivo JSON por recorrido en la carpeta privada de la app (no necesita migración de Room). */
class FileDxfComparisonStore(private val dir: File) : DxfComparisonStore {
    private fun file(id: Long) = File(dir, "dxf_comparacion_$id.json")

    override suspend fun load(localSurveyId: Long): SavedDxfComparison? = withContext(Dispatchers.IO) {
        val f = file(localSurveyId)
        if (!f.exists()) null
        else runCatching { MetrikJson.decodeFromString(SavedDxfComparison.serializer(), f.readText()) }.getOrNull()
    }

    override suspend fun save(localSurveyId: Long, comparison: SavedDxfComparison) = withContext(Dispatchers.IO) {
        dir.mkdirs()
        // Se escribe en un temporal y se renombra: un corte a mitad no deja un archivo roto.
        val tmp = File(dir, "dxf_comparacion_$localSurveyId.tmp")
        tmp.writeText(MetrikJson.encodeToString(SavedDxfComparison.serializer(), comparison))
        if (!tmp.renameTo(file(localSurveyId))) { file(localSurveyId).delete(); tmp.renameTo(file(localSurveyId)) }
        Unit
    }

    override suspend fun delete(localSurveyId: Long) = withContext(Dispatchers.IO) { file(localSurveyId).delete(); Unit }
}
