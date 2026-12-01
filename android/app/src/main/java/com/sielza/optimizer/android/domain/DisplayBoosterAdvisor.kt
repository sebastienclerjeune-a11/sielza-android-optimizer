package com.sielza.optimizer.android.domain

import java.util.Locale

/** Valor puro: un modo físico informado por Android. No es un FPS del juego. */
data class DisplayModeValue(
    val widthPx: Int,
    val heightPx: Int,
    val hz: Float? = null,
)

data class DisplayBoosterReport(
    val activeHzText: String,
    val supportedHzText: String,
    val modeLines: List<String>,
    val powerSaveText: String,
    val manufacturerNote: String,
    val guide: List<String>,
    val canChangeFromApp: Boolean,
    val warning: String,
)

/** Solo lectura y guía. No contiene ningún cambio de Hz. */
object DisplayBoosterAdvisor {

    fun build(
        activeHz: Float?,
        modes: List<DisplayModeValue>,
        powerSave: Boolean,
    ): DisplayBoosterReport {
        val validHz = modes.mapNotNull { it.hz?.takeIf { hz -> hz > 0f && hz.isFinite() } }
            .distinct()
            .sorted()
        val active = activeHz?.takeIf { it > 0f && it.isFinite() }

        val modeLines = modes.map { mode ->
            val resolution = if (mode.widthPx > 0 && mode.heightPx > 0) {
                "${mode.widthPx} × ${mode.heightPx}"
            } else {
                "No disponible"
            }
            "$resolution · ${formatHz(mode.hz)}"
        }.distinct()

        return DisplayBoosterReport(
            activeHzText = formatHz(active),
            supportedHzText = if (validHz.isEmpty()) "No disponible" else validHz.joinToString(" / ") { formatHz(it) },
            modeLines = modeLines.ifEmpty { listOf("No disponible") },
            powerSaveText = if (powerSave) {
                "Ahorro de energía activo: el sistema puede limitar la frecuencia. Revisa batería antes de medir."
            } else {
                "Ahorro de energía desactivado según Android."
            },
            manufacturerNote = "Cada fabricante decide qué modos expone y cuáles permite seleccionar. " +
                "Un modo no listado no puede desbloquearse desde Sielza.",
            guide = listOf(
                "Abre Ajustes del dispositivo > Pantalla > Frecuencia de actualización (el nombre varía por fabricante).",
                "Selecciona solo un modo ofrecido por tu dispositivo y vuelve a Sielza para volver a detectar.",
                "Mide temperatura y batería antes y después; una mayor tasa de refresco puede consumir más.",
            ),
            canChangeFromApp = false,
            warning = "Los Hz son de la pantalla; los FPS los genera el juego. " +
                "Sielza no promete 120/144 FPS ni usa reflexión, APIs ocultas, suplantación de modelo o firmware modificado.",
        )
    }

    private fun formatHz(hz: Float?): String = if (hz != null && hz > 0f && hz.isFinite()) {
        String.format(Locale.US, "%.0f Hz", hz)
    } else {
        "No disponible"
    }
}
