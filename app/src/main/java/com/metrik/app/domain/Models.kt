package com.metrik.app.domain

import com.metrik.app.core.geometry.Point
import kotlinx.serialization.Serializable

/**
 * Tipo de medición, igual que en el backend. [IMPORTED] = medido sobre un plano a escala importado (CU-05): la app no
 * lo crea, pero lo recibe al abrir una medición del servidor. [shortLabel] es el texto de las listas.
 */
enum class SurveyMode(val api: String, val label: String, val shortLabel: String) {
    INTERIOR("interior", "Interior (odómetro)", "Interior"),
    EXTERIOR("exterior", "Exterior (GPS)", "Exterior (GPS)"),
    IMPORTED("imported", "Plano importado", "Plano importado"),
    ;

    /** Un ambiente con muros (interior o plano importado): admite acabados, wincha y plano de vivienda. */
    val isRoom: Boolean get() = this != EXTERIOR

    companion object {
        /** Modo según el texto de la API; uno desconocido se trata como interior (como antes). */
        fun fromApi(value: String): SurveyMode = entries.firstOrNull { it.api == value } ?: INTERIOR
    }
}

/**
 * Lectura GPS. [satellites] y [cn0DbHz] describen la calidad de la señal (RF-20); [vertexId] marca las
 * lecturas tomadas quieto sobre una esquina (stop-and-go, RF-18). Los tres son opcionales: los
 * recorridos guardados antes de esta versión se siguen leyendo igual.
 */
@Serializable
data class GpsSample(
    val lat: Double,
    val lon: Double,
    val accuracyM: Double,
    val timestampS: Double,
    val satellites: Int? = null,
    val cn0DbHz: Double? = null,
    val vertexId: Int? = null,
    /**
     * Velocidad Doppler del GPS (m/s), si el celular la informa. No se guarda ni se envía: solo sirve para
     * saber si la persona está quieta (el Doppler casi no sufre los rebotes que hacen "pasear" la posición).
     */
    @kotlinx.serialization.Transient val speedMps: Double? = null,
    /**
     * Antigüedad del fix al llegar a la app (s, con el reloj monótono del celular). No se guarda: sirve para comparar
     * la lectura con donde estaban los pasos cuando se tomó (el GPS llega ~0,5–1 s tarde).
     */
    @kotlinx.serialization.Transient val ageS: Double? = null,
)

/** Puerta marcada al medir («Puerta aquí»): nombre del ambiente al que lleva y posición en el recorrido (m). */
@Serializable
data class DoorMark(val name: String, val x: Double, val y: Double)

/**
 * Metadatos de la medición. [doors] y [startDoor] sirven para unir los ambientes automáticamente
 * (CU-08): las puertas marcadas en un ambiente de referencia (el pasillo) y la puerta en la que empezó
 * este ambiente. Solo se guardan en el celular: al backend se envían los puntos al armar la planta.
 */
@Serializable
data class CaptureInfo(
    val odometry: String,
    val trackingLossS: Double,
    val durationS: Double,
    val transport: String? = null,
    val doors: List<DoorMark> = emptyList(),
    val startDoor: String? = null,
)

/** Recorrido guardado en el celular (se sincroniza con el backend cuando hay conexión, RF-17). */
data class LocalSurvey(
    val id: Long = 0,
    val projectId: Int,
    val name: String,
    val mode: SurveyMode,
    val points: List<Point> = emptyList(),
    val corners: List<Point>? = null,
    val gps: List<GpsSample>? = null,
    /** Etapas del procesamiento en el celular (nombre → puntos), para ver en cuál nace el error. Solo exterior. */
    val stages: Map<String, List<Point>>? = null,
    val capture: CaptureInfo? = null,
    val vertices: List<Point>,
    val areaM2: Double,
    val perimeterM: Double,
    val scaleDenominator: Int,
    val closed: Boolean = true,
    val remoteId: Int? = null,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val synced: Boolean get() = remoteId != null
}
