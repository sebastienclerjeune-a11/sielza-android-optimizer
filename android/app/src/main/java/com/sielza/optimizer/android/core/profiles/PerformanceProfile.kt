package com.sielza.optimizer.android.core.profiles

enum class ProfileMode {
    RENDIMIENTO,
    EQUILIBRADO,
    BATERIA,
}

data class PerformanceProfile(
    val id: String,
    val title: String,
    val gamePackage: String?,
    val mode: ProfileMode,
    val summary: String,
    val changes: List<String>,
    val risk: String,
    val requiresShizuku: Boolean,
    val reversible: Boolean,
)

object ProfileCatalog {

    const val FREE_FIRE = "com.dts.freefireth"
    const val FREE_FIRE_MAX = "com.dts.freefiremax"

    fun profilesFor(deviceHasFreeFire: Boolean, deviceHasFreeFireMax: Boolean): List<PerformanceProfile> {
        val availableGames = mutableListOf<String>()
        if (deviceHasFreeFire) availableGames += FREE_FIRE
        if (deviceHasFreeFireMax) availableGames += FREE_FIRE_MAX

        if (availableGames.isEmpty()) return emptyList()

        return availableGames.flatMap { gamePackage ->
            val gameName = if (gamePackage == FREE_FIRE) "Free Fire" else "Free Fire Max"
            listOf(
                PerformanceProfile(
                    id = "${gamePackage}.rendimiento",
                    title = "$gameName - Rendimiento",
                    gamePackage = gamePackage,
                    mode = ProfileMode.RENDIMIENTO,
                    summary = "Perfil base para priorizar fluidez sin modificar el juego.",
                    changes = listOf(
                        "Registrar estado inicial del dispositivo",
                        "Preparar adjustments reversibles del sistema cuando estén disponibles",
                        "No modificar archivos del juego",
                    ),
                    risk = "Bajo",
                    requiresShizuku = true,
                    reversible = true,
                ),
                PerformanceProfile(
                    id = "${gamePackage}.equilibrado",
                    title = "$gameName - Equilibrado",
                    gamePackage = gamePackage,
                    mode = ProfileMode.EQUILIBRADO,
                    summary = "Equilibrio entre fluidez, temperatura y batería.",
                    changes = listOf(
                        "Registrar estado inicial del dispositivo",
                        "Aplicar solo acciones seguras y confirmadas",
                        "No modificar archivos del juego",
                    ),
                    risk = "Bajo",
                    requiresShizuku = true,
                    reversible = true,
                ),
                PerformanceProfile(
                    id = "${gamePackage}.bateria",
                    title = "$gameName - Batería",
                    gamePackage = gamePackage,
                    mode = ProfileMode.BATERIA,
                    summary = "Priorizar duración de batería y reducir calor.",
                    changes = listOf(
                        "Registrar estado inicial del dispositivo",
                        "Preparar acciones de ahorro reversibles",
                        "No modificar archivos del juego",
                    ),
                    risk = "Bajo",
                    requiresShizuku = true,
                    reversible = true,
                ),
            )
        }
    }
}
