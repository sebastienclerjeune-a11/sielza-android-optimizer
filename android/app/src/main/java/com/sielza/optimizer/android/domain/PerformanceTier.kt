package com.sielza.optimizer.android.domain

enum class PerformanceTier { LOW, MID, HIGH }

enum class MotionLevel { REDUCED, NORMAL, FULL }

data class TierDecision(
    val tier: PerformanceTier,
    val motionLevel: MotionLevel,
    val reason: String,
)

/**
 * Clasificación por capacidades detectadas, no por marca/modelo.
 * La app usa esto para bajar sus propios efectos en gama baja; nunca para
 * cambiar ajustes del juego ni del sistema.
 */
object DeviceTierEvaluator {

    private const val LOW_RAM_MB = 3_072L
    private const val MID_RAM_MB = 5_120L
    private const val MIN_COMFORTABLE_API = 26

    fun evaluate(totalMemoryMb: Long, apiLevel: Int): TierDecision = when {
        totalMemoryMb <= LOW_RAM_MB || apiLevel < MIN_COMFORTABLE_API -> TierDecision(
            tier = PerformanceTier.LOW,
            motionLevel = MotionLevel.REDUCED,
            reason = "RAM detectada ${totalMemoryMb} MB o Android API $apiLevel. " +
                "Se reducen animaciones y efectos para no cargar el teléfono.",
        )
        totalMemoryMb <= MID_RAM_MB -> TierDecision(
            tier = PerformanceTier.MID,
            motionLevel = MotionLevel.NORMAL,
            reason = "RAM detectada ${totalMemoryMb} MB. " +
                "Animaciones normales y sin efectos pesados.",
        )
        else -> TierDecision(
            tier = PerformanceTier.HIGH,
            motionLevel = MotionLevel.FULL,
            reason = "RAM detectada ${totalMemoryMb} MB. " +
                "Se pueden usar animaciones completas, siempre midiendo el consumo.",
        )
    }
}
