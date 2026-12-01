package com.sielza.optimizer.android.domain.resolution

import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/** Modos soportados por el laboratorio. No implican que la app pueda aplicarlos. */
enum class ResolutionMode {
    ORIGINAL,
    REDUCED,
    STRETCHED,
    DPI,
}

/** Estado de compatibilidad visible en la UI. */
enum class ResolutionCompatibility {
    COMPATIBLE,
    EXPERIMENTAL,
    BLOCKED,
}

/** Riesgo de la opción, alineado con el lenguaje del proyecto. */
enum class ResolutionRisk { BAJO, MEDIO, ALTO }

data class DisplayState(
    val widthPx: Int,
    val heightPx: Int,
    val densityDpi: Int,
    /** Tasa de refresco activa si se conoce; 0f si no. */
    val refreshRateHz: Float = 0f,
) {
    val isValid: Boolean get() = widthPx > 0 && heightPx > 0 && densityDpi > 0

    val aspectRatio: Float
        get() = if (heightPx > 0) widthPx.toFloat() / heightPx.toFloat() else 0f

    fun aspectLabel(): String {
        if (widthPx <= 0 || heightPx <= 0) return "N/D"
        val gcd = gcd(widthPx, heightPx)
        return "${widthPx / gcd}:${heightPx / gcd}"
    }

    fun label(): String = if (isValid) "${widthPx}x${heightPx} @ ${densityDpi}dpi" else "No disponible"
}

data class ResolutionOption(
    val id: String,
    val mode: ResolutionMode,
    val label: String,
    val widthPx: Int,
    val heightPx: Int,
    val densityDpi: Int,
    val compatibility: ResolutionCompatibility,
    val risk: ResolutionRisk,
    val reason: String,
    /** Texto corto para la UI: qué se espera si se aplicara. */
    val expectedEffect: String,
    /** Advertencia visible obligatoria; vacío si no aplica. */
    val warning: String = "",
    val sameAspectRatio: Boolean = true,
    /** Factor usado en reducidas. null en el resto de modos. */
    val scaleFactor: Float? = null,
) {
    val isSelectable: Boolean get() = compatibility != ResolutionCompatibility.BLOCKED
}

data class ResolutionLabInput(
    /** Base usada para generar opciones. Nunca un valor fijo de otro dispositivo. */
    val current: DisplayState,
    /** Origen real del dato base, para no confundir modo activo con ventana de app. */
    val baseSource: String = "Estado detectado",
    /** Valores originales de fábrica si se conocen; null si Android no los expone. */
    val original: DisplayState? = null,
    val supportedRefreshRatesHz: List<Float> = emptyList(),
    val shizukuReady: Boolean = false,
    /** La reversión debe estar verificada en dispositivo de laboratorio antes de habilitar. */
    val rollbackVerifiedOnLab: Boolean = false,
    /** Solo puede activarlo un flag explícito de laboratorio; nunca por modelo/resolución fija. */
    val protectedTestDevice: Boolean = false,
)

enum class ResolutionTransactionStatus {
    PENDING_CONFIRMATION,
    CONFIRMED,
    RESTORED,
    FAILED,
    ROLLBACK_REQUIRED,
}

data class ResolutionTransaction(
    val id: String,
    val createdAtMillis: Long,
    val confirmationDeadlineMillis: Long,
    val original: DisplayState,
    val target: DisplayState,
    val mode: ResolutionMode,
    val status: ResolutionTransactionStatus,
    val reason: String = "",
)

data class ResolutionApplyGate(
    val canApply: Boolean,
    val reason: String,
)

private fun gcd(a: Int, b: Int): Int {
    var x = abs(a)
    var y = abs(b)
    while (y != 0) {
        val t = x % y
        x = y
        y = t
    }
    return if (x == 0) 1 else x
}

/** Formatea una relación de aspecto para mostrar sin prometer exactitud falsa. */
fun formatAspectRatio(widthPx: Int, heightPx: Int): String {
    if (widthPx <= 0 || heightPx <= 0) return "N/D"
    val g = gcd(widthPx, heightPx)
    val w = widthPx / g
    val h = heightPx / g
    val ratio = widthPx.toFloat() / heightPx.toFloat()
    return String.format(Locale.US, "%d:%d (%.2f:1)", w, h, ratio)
}
