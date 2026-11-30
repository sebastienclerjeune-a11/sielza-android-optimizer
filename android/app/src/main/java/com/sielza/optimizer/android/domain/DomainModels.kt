package com.sielza.optimizer.android.domain

/**
 * Modelos puros del dominio.
 *
 * Esta capa NO debe importar Android, Shizuku, Compose ni ningún módulo `core`.
 * Es la fuente de verdad para reglas de compatibilidad, riesgo y estado.
 */

enum class Risk { BAJO, MEDIO, ALTO }

enum class ActionStatus { SEGURA, AVANZADA, EXPERIMENTAL, DESCARTADA }

enum class Capability {
    MONITOR_SALUD,
    DND,
    ANIMACIONES_SISTEMA,
    REFRESH_RATE,
    RESOLUCION_PANTALLA,
    FPS_JUEGO,
    PERFILES_JUEGO,
    SHIZUKU,
}

sealed class Availability {
    data object Available : Availability()
    data class Unavailable(val reason: String) : Availability()
}

data class CapabilitySet(val entries: Map<Capability, Availability>) {
    fun isAvailable(capability: Capability): Boolean =
        entries[capability] is Availability.Available

    fun reason(capability: Capability): String? =
        (entries[capability] as? Availability.Unavailable)?.reason

    fun availableCapabilities(): List<Capability> =
        entries.filterValues { it is Availability.Available }.keys.toList()
}

/**
 * Entrada del evaluador. Intencionalmente no incluye marca/modelo: las decisiones
 * se toman por capacidades detectadas, no por listas de modelos (COMPATIBILIDAD.md).
 */
data class DeviceCapabilitiesInput(
    val apiLevel: Int,
    val totalMemoryMb: Long,
    val refreshRatesHz: List<Float> = emptyList(),
    val displayResolutionKnown: Boolean = false,
    val shizukuReady: Boolean = false,
    val notificationPolicyAccessGranted: Boolean = false,
    val thermalApiAvailable: Boolean = false,
    val batteryApiAvailable: Boolean = false,
    val freeFireInstalled: Boolean = false,
    val freeFireMaxInstalled: Boolean = false,
    val gameFpsSpikeValidated: Boolean = false,
)

/** Contrato obligatorio de AGENTS.md para cualquier acción. */
data class ActionDefinition(
    val id: String,
    val name: String,
    val whatChanges: String,
    val whyItHelps: String,
    val permissions: List<String>,
    val compatibility: String,
    val risk: Risk,
    val metricToWatch: String,
    val revert: String,
    val status: ActionStatus,
    val capability: Capability,
)

data class SkippedAction(
    val action: ActionDefinition,
    val reason: String,
)

data class Plan(
    val included: List<ActionDefinition>,
    val skipped: List<SkippedAction>,
) {
    val isEmpty: Boolean get() = included.isEmpty()
}

enum class ProfileMode { RENDIMIENTO, EQUILIBRADO, BATERIA }

/** Recomendación, nunca aplicación automática de un perfil. */
data class ProfileSuggestion(
    val mode: ProfileMode,
    val reason: String,
)
