package com.sielza.optimizer.android.core.metrics

/**
 * Lectura puntual de salud del dispositivo. No cambia ningún ajuste.
 * Los campos nullable indican que la API no está disponible en ese Android/dispositivo.
 */
data class HealthSnapshot(
    val timestamp: String,
    val totalMemoryMb: Long,
    val availableMemoryMb: Long,
    val lowMemory: Boolean,
    val batteryPercent: Int?,
    val batteryCharging: Boolean,
    val batteryTemperatureC: Float?,
    val thermalStatus: Int?,
    val thermalHeadroom: Float?,
    val hasThermalApi: Boolean,
    val hasBatteryApi: Boolean,
) {
    val thermalLabel: String
        get() = thermalStatus?.let { THERMAL_LABELS.getOrNull(it) ?: "Desconocido ($it)" }
            ?: "No disponible"

    private companion object {
        val THERMAL_LABELS = listOf(
            "Ninguno",
            "Ligero",
            "Moderado",
            "Severo",
            "Crítico",
            "Apagado",
            "Emergencia",
        )
    }
}
