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
object DisplayFactsMapper {

    fun toLabInput(facts: DeviceDisplayFacts): ResolutionLabInput {
        val density = facts.logicalDensityDpi ?: 0
        val active = facts.activeMode
        val window = facts.appWindow
        val base: DisplayState
        val source: String

        when {
            active != null && active.isValid -> {
                base = DisplayState(
                    widthPx = active.widthPx ?: 0,
                    heightPx = active.heightPx ?: 0,
                    densityDpi = density,
                    refreshRateHz = facts.activeRefreshRateHz ?: active.refreshRateHz ?: 0f,
                )
                source = "Modo activo detectado"
            }
            window != null && window.isValid -> {
                base = DisplayState(
                    widthPx = window.widthPx ?: 0,
                    heightPx = window.heightPx ?: 0,
                    densityDpi = density,
                    refreshRateHz = facts.activeRefreshRateHz ?: 0f,
                )
                source = "Ventana lógica de la app"
            }
            else -> {
                base = DisplayState(0, 0, 0)
                source = "No disponible"
            }
        }

        return ResolutionLabInput(
            current = base,
            baseSource = source,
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
