package com.sielza.optimizer.android.domain

/**
 * Compone un plan a partir de las capacidades detectadas.
 * Solo genera una vista previa: no ejecuta acciones ni toca el dispositivo.
 */
object ProfilePlanner {

    fun buildPlan(capabilities: CapabilitySet): Plan {
        val included = mutableListOf<ActionDefinition>()
        val skipped = mutableListOf<SkippedAction>()

        ActionCatalog.mvpCandidates.forEach { action ->
            when (val availability = capabilities.entries[action.capability]) {
                is Availability.Available -> included += action
                is Availability.Unavailable ->
                    skipped += SkippedAction(action, availability.reason)
                null ->
                    skipped += SkippedAction(
                        action,
                        "Capacidad no evaluada: ${action.capability}",
                    )
            }
        }

        return Plan(included = included, skipped = skipped)
    }
}
