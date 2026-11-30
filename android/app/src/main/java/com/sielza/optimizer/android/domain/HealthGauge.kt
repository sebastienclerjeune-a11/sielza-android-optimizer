package com.sielza.optimizer.android.domain

import java.util.Locale
import kotlin.math.roundToInt

/** Tono visual de un gauge del HUD. No implica ninguna acción sobre el sistema. */
enum class GaugeTone { OK, WARN, DANGER, NEUTRAL }

data class GaugeReading(
    /** Valor normalizado 0..1 para dibujar el arco. */
    val fraction: Float,
    /** Texto legible para el usuario. */
    val displayValue: String,
    val tone: GaugeTone,
)

/**
 * Traduce métricas reales del monitor a valores dibujables en el HUD.
 * Dominio puro: sin Android, sin Compose y sin efectos secundarios.
 */
object HealthGaugeCalculator {

    fun ram(availableMb: Long, totalMb: Long): GaugeReading {
        if (totalMb <= 0L) return GaugeReading(0f, "N/D", GaugeTone.NEUTRAL)
        val fraction = (availableMb.toFloat() / totalMb.toFloat()).coerceIn(0f, 1f)
        val tone = when {
            fraction < 0.15f -> GaugeTone.DANGER
            fraction < 0.25f -> GaugeTone.WARN
            else -> GaugeTone.OK
        }
        return GaugeReading(
            fraction = fraction,
            displayValue = "${(fraction * 100f).roundToInt()} % libre",
            tone = tone,
        )
    }

    fun battery(percent: Int?, charging: Boolean): GaugeReading {
        if (percent == null) return GaugeReading(0f, "N/D", GaugeTone.NEUTRAL)
        val clamped = percent.coerceIn(0, 100)
        val tone = when {
            charging -> GaugeTone.OK
            clamped <= 15 -> GaugeTone.DANGER
            clamped <= 30 -> GaugeTone.WARN
            else -> GaugeTone.OK
        }
        val text = if (charging) "$clamped % (cargando)" else "$clamped %"
        return GaugeReading(clamped / 100f, text, tone)
    }

    /**
     * Espacio interno libre. No es RAM: se usa para avisar de que al juego le cuesta
     * actualizarse o guardar datos, no para prometer rendimiento.
     */
    fun storage(freeMb: Long, totalMb: Long): GaugeReading {
        if (totalMb <= 0L || freeMb < 0L) return GaugeReading(0f, "N/D", GaugeTone.NEUTRAL)
        val fraction = (freeMb.toFloat() / totalMb.toFloat()).coerceIn(0f, 1f)
        val tone = when {
            fraction < 0.05f -> GaugeTone.DANGER
            fraction < 0.12f -> GaugeTone.WARN
            else -> GaugeTone.OK
        }
        return GaugeReading(
            fraction = fraction,
            displayValue = String.format(Locale.getDefault(), "%.1f GB", freeMb / 1024.0),
            tone = tone,
        )
    }

    fun temperature(celsius: Float?): GaugeReading {
        if (celsius == null || !celsius.isFinite()) {
            return GaugeReading(0f, "N/D", GaugeTone.NEUTRAL)
        }
        // Rango visual 20..60 °C. Fuera de rango se recorta, no se inventa.
        val fraction = ((celsius - 20f) / 40f).coerceIn(0f, 1f)
        val tone = when {
            celsius < 38f -> GaugeTone.OK
            celsius < 45f -> GaugeTone.WARN
            else -> GaugeTone.DANGER
        }
        return GaugeReading(
            fraction = fraction,
            displayValue = String.format(Locale.getDefault(), "%.1f °C", celsius),
            tone = tone,
        )
    }
}
