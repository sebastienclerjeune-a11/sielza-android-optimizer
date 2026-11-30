package com.sielza.optimizer.android.domain

import kotlin.math.abs

/** Entrada pura para comparar dos lecturas de salud (sin Android). */
data class HealthMetrics(
    val availableMemoryMb: Double?,
    val batteryPercent: Double?,
    val batteryTemperatureC: Double?,
    val thermalStatus: Double?,
)

data class MetricDelta(
    val name: String,
    val before: Double,
    val after: Double,
    val unit: String,
    val change: Double,
    val notable: Boolean,
)

/**
 * Tolerancias de docs/MEDICION.md: una variación menor se informa como
 * "sin cambio detectable" en lugar de presentarse como mejora.
 */
object HealthComparison {

    const val RAM_TOLERANCE_RATIO = 0.05
    const val BATTERY_TOLERANCE_POINTS = 2.0
    const val TEMPERATURE_TOLERANCE_C = 1.0
    const val THERMAL_TOLERANCE_LEVELS = 1.0

    fun compare(before: HealthMetrics, after: HealthMetrics): List<MetricDelta> {
        val result = mutableListOf<MetricDelta>()

        addDelta(
            result = result,
            name = "RAM disponible",
            before = before.availableMemoryMb,
            after = after.availableMemoryMb,
            unit = "MB",
            tolerance = before.availableMemoryMb?.let { abs(it) * RAM_TOLERANCE_RATIO },
        )
        addDelta(
            result = result,
            name = "Batería",
            before = before.batteryPercent,
            after = after.batteryPercent,
            unit = "%",
            tolerance = BATTERY_TOLERANCE_POINTS,
        )
        addDelta(
            result = result,
            name = "Temperatura de batería",
            before = before.batteryTemperatureC,
            after = after.batteryTemperatureC,
            unit = "°C",
            tolerance = TEMPERATURE_TOLERANCE_C,
        )
        addDelta(
            result = result,
            name = "Estado térmico",
            before = before.thermalStatus,
            after = after.thermalStatus,
            unit = "nivel",
            tolerance = THERMAL_TOLERANCE_LEVELS,
        )

        return result
    }

    fun hasNotableChange(deltas: List<MetricDelta>): Boolean = deltas.any { it.notable }

    /** Texto legible para el nivel térmico de Android (0 = sin estrés). */
    fun thermalLabel(status: Double): String = when (status.toInt()) {
        0 -> "Sin estrés"
        1 -> "Ligero"
        2 -> "Moderado"
        3 -> "Severo"
        4 -> "Crítico"
        5 -> "Emergencia"
        6 -> "Apagado"
        else -> "Nivel ${status.toInt()}"
    }

    private fun addDelta(
        result: MutableList<MetricDelta>,
        name: String,
        before: Double?,
        after: Double?,
        unit: String,
        tolerance: Double?,
    ) {
        if (before == null || after == null || tolerance == null) return
        val change = after - before
        result += MetricDelta(
            name = name,
            before = before,
            after = after,
            unit = unit,
            change = change,
            notable = abs(change) >= tolerance,
        )
    }
}
