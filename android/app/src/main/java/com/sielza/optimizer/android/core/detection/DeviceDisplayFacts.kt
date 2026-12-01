package com.sielza.optimizer.android.core.detection

/**
 * Hechos de pantalla ya detectados. Esta clase es pura (sin Android) para poder
 * probar la lógica que consume la UI. Un valor null significa "No disponible":
 * nunca se rellena con valores de otro dispositivo.
 */
data class PixelSize(
    val widthPx: Int?,
    val heightPx: Int?,
) {
    val isValid: Boolean get() = widthPx != null && heightPx != null && widthPx > 0 && heightPx > 0
}

data class DisplayModeInfo(
    val widthPx: Int?,
    val heightPx: Int?,
    val refreshRateHz: Float? = null,
) {
    val isValid: Boolean get() = widthPx != null && heightPx != null && widthPx > 0 && heightPx > 0

    fun label(): String = if (isValid) {
        val hz = refreshRateHz?.takeIf { it > 0f && it.isFinite() }
        if (hz != null) "${widthPx} × ${heightPx} · ${String.format("%.0f", hz)} Hz"
        else "${widthPx} × ${heightPx}"
    } else {
        "No disponible"
    }
}

data class DeviceDisplayFacts(
    /** A. Modo activo informado por Android (píxeles del modo, no dp). */
    val activeMode: DisplayModeInfo? = null,
    /** B. Ventana lógica de esta app en píxeles (incluye decoración de ventana). */
    val appWindow: PixelSize? = null,
    /** C. Área útil después de barras del sistema visibles, en píxeles. */
    val contentArea: PixelSize? = null,
    /** Densidad lógica de la app. No es resolución. */
    val logicalDensityDpi: Int? = null,
    /** Frecuencia activa del display, no FPS del juego. */
    val activeRefreshRateHz: Float? = null,
    /** Modos soportados por el display; Hz y tamaños pueden variar. */
    val supportedModes: List<DisplayModeInfo> = emptyList(),
    /**
     * Resolución física nativa del panel. Android no la expone de forma fiable
     * desde una app normal, por eso el detector la deja null por defecto.
     */
    val nativePanel: PixelSize? = null,
)

fun PixelSize?.label(): String =
    if (this != null && isValid) "$widthPx × $heightPx" else "No disponible"

fun Int?.dpiLabel(): String =
    if (this != null && this > 0) "$this dpi" else "No disponible"

fun Float?.hzLabel(): String =
    if (this != null && this > 0f && isFinite()) "${String.format("%.0f", this)} Hz" else "No disponible"
