package com.sielza.optimizer.android.domain

import com.sielza.optimizer.android.domain.Availability.Available
import com.sielza.optimizer.android.domain.Availability.Unavailable

/**
 * Reglas de docs/COMPATIBILIDAD.md y Claude Tanda 1 expressadas en Kotlin puro.
 * No consulta el dispositivo: recibe un [DeviceCapabilitiesInput] ya detectado.
 */
object CapabilityEvaluator {

    /**
     * `ActivityManager.MemoryInfo.totalMem` suele informar menos que la RAM comercial.
     * Estos umbrales evitan tratar un teléfono de 4 GB como si tuviera 2 GB.
     */
    const val LOW_RAM_DETECTED_MB = 3_072L
    const val MID_RAM_DETECTED_MB = 5_120L

    private const val MIN_API_FOR_DND = 23
    private const val MIN_API_FOR_DISPLAY_MODES = 23

    fun evaluate(input: DeviceCapabilitiesInput): CapabilitySet {
        val distinctRefreshRates = input.refreshRatesHz.distinct().size

        val monitor = if (input.apiLevel >= 24) {
            Available
        } else {
            Unavailable("Se requiere Android 7 (API 24) o superior.")
        }

        val dnd = when {
            input.apiLevel < MIN_API_FOR_DND ->
                Unavailable("El modo no disturbar requiere API 23 o superior.")
            !input.notificationPolicyAccessGranted ->
                Unavailable("Requiere permiso de acceso a la política de notificaciones.")
            else -> Available
        }

        val shizuku = if (input.shizukuReady) {
            Available
        } else {
            Unavailable("Requiere Shizuku activo con permiso concedido.")
        }

        val animations = when (shizuku) {
            is Available -> Available
            is Unavailable -> Unavailable("Escala de animaciones: ${shizuku.reason}")
        }

        val refreshRate = when {
            input.apiLevel < MIN_API_FOR_DISPLAY_MODES ->
                Unavailable("Los modos de pantalla requieren API 23 o superior.")
            distinctRefreshRates <= 1 ->
                Unavailable("El sistema no expone varios modos de refresco.")
            !input.shizukuReady ->
                Unavailable("El cambio a nivel de sistema requiere Shizuku activo.")
            else -> Available
        }

        val resolution = when {
            input.apiLevel < 24 ->
                Unavailable("El cambio de resolución requiere Android 7 (API 24) o superior.")
            !input.displayResolutionKnown ->
                Unavailable("No se pudo leer la resolución física de la pantalla.")
            !input.shizukuReady ->
                Unavailable("El cambio de resolución requiere Shizuku activo.")
            else -> Available
        }

        val gameFps = when {
            !input.gameFpsSpikeValidated ->
                Unavailable("Pendiente de spike técnico; no se habilita sin validar en dispositivo real.")
            !input.shizukuReady ->
                Unavailable("La medición de otra app requiere Shizuku activo.")
            else -> Available
        }

        val gameProfiles = if (input.freeFireInstalled || input.freeFireMaxInstalled) {
            Available
        } else {
            Unavailable("No se detectó Free Fire ni Free Fire Max.")
        }

        return CapabilitySet(
            mapOf(
                Capability.MONITOR_SALUD to monitor,
                Capability.DND to dnd,
                Capability.SHIZUKU to shizuku,
                Capability.ANIMACIONES_SISTEMA to animations,
                Capability.REFRESH_RATE to refreshRate,
                Capability.RESOLUCION_PANTALLA to resolution,
                Capability.FPS_JUEGO to gameFps,
                Capability.PERFILES_JUEGO to gameProfiles,
            )
        )
    }

    /**
     * Sugerencia basada en RAM detectada. La app muestra el motivo y el usuario decide;
     * nunca aplica un perfil automáticamente.
     */
    fun suggestProfile(input: DeviceCapabilitiesInput): ProfileSuggestion = when {
        input.totalMemoryMb <= LOW_RAM_DETECTED_MB -> ProfileSuggestion(
            mode = ProfileMode.RENDIMIENTO,
            reason = "RAM detectada ${input.totalMemoryMb} MB (umbral $LOW_RAM_DETECTED_MB MB). " +
                "Recomendación basada en capacidades; la app no la aplica automáticamente.",
        )
        input.totalMemoryMb <= MID_RAM_DETECTED_MB -> ProfileSuggestion(
            mode = ProfileMode.EQUILIBRADO,
            reason = "RAM detectada ${input.totalMemoryMb} MB (umbral $MID_RAM_DETECTED_MB MB). " +
                "Recomendación basada en capacidades; la app no la aplica automáticamente.",
        )
        else -> ProfileSuggestion(
            mode = ProfileMode.EQUILIBRADO,
            reason = "RAM detectada ${input.totalMemoryMb} MB. " +
                "Recomendación basada en capacidades; la app no la aplica automáticamente.",
        )
    }
}
