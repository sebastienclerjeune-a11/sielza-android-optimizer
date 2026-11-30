package com.sielza.optimizer.android.domain

data class GameSettingRecommendation(
    val setting: String,
    val value: String,
    val why: String,
)

/**
 * Recomendaciones para los ajustes que el usuario cambia DENTRO del juego.
 * La app no modifica el juego, sus archivos ni sus texturas.
 */
object GameSettingsAdvisor {

    fun forTier(tier: PerformanceTier): List<GameSettingRecommendation> = when (tier) {
        PerformanceTier.LOW -> listOf(
            GameSettingRecommendation(
                setting = "Calidad gráfica",
                value = "La más baja o “Suave”",
                why = "Reduce texturas, sombras y efectos; ayuda a bajar calor y carga gráfica.",
            ),
            GameSettingRecommendation(
                setting = "FPS del juego",
                value = "Estándar; sube solo si se mantiene estable",
                why = "Un FPS alto inestable calienta más y se siente peor que uno estable.",
            ),
            GameSettingRecommendation(
                setting = "Brillo de pantalla",
                value = "Medio",
                why = "El brillo alto consume batería y genera calor.",
            ),
            GameSettingRecommendation(
                setting = "Apps en segundo plano",
                value = "Cierra las que no uses",
                why = "Libera RAM y reduce trabajo del sistema.",
            ),
            GameSettingRecommendation(
                setting = "Modo juego del fabricante",
                value = "Actívalo si existe",
                why = "Puede priorizar el juego; depende de la marca.",
            ),
        )
        PerformanceTier.MID -> listOf(
            GameSettingRecommendation(
                setting = "Calidad gráfica",
                value = "Estándar o “Equilibrada”",
                why = "Buen balance entre ver bien y no forzar el teléfono.",
            ),
            GameSettingRecommendation(
                setting = "FPS del juego",
                value = "Alto si la temperatura se mantiene estable",
                why = "La estabilidad importa más que el número máximo.",
            ),
            GameSettingRecommendation(
                setting = "Brillo de pantalla",
                value = "Medio",
                why = "Menos calor y más autonomía.",
            ),
        )
        PerformanceTier.HIGH -> listOf(
            GameSettingRecommendation(
                setting = "Calidad gráfica",
                value = "Alta o Ultra, vigilando la temperatura",
                why = "El hardware puede con ello, pero el calor sigue siendo el límite.",
            ),
            GameSettingRecommendation(
                setting = "FPS del juego",
                value = "El máximo estable que permita el juego",
                why = "No se promete 120/144; depende del juego y del panel.",
            ),
            GameSettingRecommendation(
                setting = "Brillo de pantalla",
                value = "El que uses normalmente",
                why = "Sin necesidad de bajarlo si no hay problemas de calor.",
            ),
        )
    }
}
