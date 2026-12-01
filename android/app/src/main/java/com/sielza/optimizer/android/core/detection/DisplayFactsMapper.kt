package com.sielza.optimizer.android.core.detection

import com.sielza.optimizer.android.domain.resolution.DisplayState
import com.sielza.optimizer.android.domain.resolution.ResolutionLabInput

/**
 * Traduce hechos detectados al input puro del Resolution Lab.
 *
 * Regla importante: la base es del dispositivo actual. Se prefiere el modo
 * activo informado por Android; si no está disponible se usa la ventana lógica
 * de la app, etiquetándola como tal. Nunca se usan valores de otro teléfono.
 */
data class DetectedBaseOption(
    val id: String,
    val label: String,
    val source: String,
    val state: DisplayState,
)

object DisplayFactsMapper {

    private const val ACTIVE_ID = "active"
    private const val WINDOW_ID = "window"

    /**
     * Todas las bases detectadas en ESTE dispositivo. La UI permite elegir una;
     * elegirla solo cambia los cálculos del laboratorio, nunca ajusta el teléfono.
     */
    fun baseOptions(facts: DeviceDisplayFacts): List<DetectedBaseOption> {
        val density = facts.logicalDensityDpi ?: 0
        val options = mutableListOf<DetectedBaseOption>()
        facts.activeMode?.takeIf { it.isValid }?.let { active ->
            options += DetectedBaseOption(
                id = ACTIVE_ID,
                label = "Activo · ${active.label()}",
                source = "Modo activo detectado",
                state = DisplayState(
                    widthPx = active.widthPx ?: 0,
                    heightPx = active.heightPx ?: 0,
                    densityDpi = density,
                    refreshRateHz = facts.activeRefreshRateHz ?: active.refreshRateHz ?: 0f,
                ),
            )
        }
        facts.appWindow?.takeIf { it.isValid }?.let { window ->
            options += DetectedBaseOption(
                id = WINDOW_ID,
                label = "Ventana · ${window.label()}",
                source = "Ventana lógica de la app",
                state = DisplayState(
                    widthPx = window.widthPx ?: 0,
                    heightPx = window.heightPx ?: 0,
                    densityDpi = density,
                    refreshRateHz = facts.activeRefreshRateHz ?: 0f,
                ),
            )
        }
        facts.supportedModes.filter { it.isValid }.forEachIndexed { index, mode ->
            options += DetectedBaseOption(
                id = "mode_$index",
                label = "Modo ${index + 1} · ${mode.label()}",
                source = "Modo compatible detectado",
                state = DisplayState(
                    widthPx = mode.widthPx ?: 0,
                    heightPx = mode.heightPx ?: 0,
                    densityDpi = density,
                    refreshRateHz = facts.activeRefreshRateHz ?: mode.refreshRateHz ?: 0f,
                ),
            )
        }
        return options.distinctBy { "${it.state.widthPx}x${it.state.heightPx}@${it.state.refreshRateHz}" }
    }

    fun toLabInput(facts: DeviceDisplayFacts, selectedBaseId: String? = null): ResolutionLabInput {
        val options = baseOptions(facts)
        val chosen = options.firstOrNull { it.id == selectedBaseId } ?: options.firstOrNull()
        val base = chosen?.state ?: DisplayState(0, 0, 0)

        return ResolutionLabInput(
            current = base,
            baseSource = chosen?.source ?: "No disponible",
            original = null,
            supportedRefreshRatesHz = facts.supportedModes
                .mapNotNull { it.refreshRateHz?.takeIf { hz -> hz > 0f && hz.isFinite() } }
                .distinct()
                .sorted(),
            // Sin enlace Shizuku real ni rollback verificado, la aplicación sigue bloqueada.
            shizukuReady = false,
            rollbackVerifiedOnLab = false,
        )
    }
}
