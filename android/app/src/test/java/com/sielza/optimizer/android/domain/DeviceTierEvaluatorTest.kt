package com.sielza.optimizer.android.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceTierEvaluatorTest {

    @Test
    fun lowRam_reducesMotion() {
        val decision = DeviceTierEvaluator.evaluate(totalMemoryMb = 3_000, apiLevel = 33)

        assertEquals(PerformanceTier.LOW, decision.tier)
        assertEquals(MotionLevel.REDUCED, decision.motionLevel)
        assertTrue(decision.reason.contains("reducen animaciones"))
    }

    @Test
    fun oldAndroid_reducesMotionEvenWithEnoughRam() {
        val decision = DeviceTierEvaluator.evaluate(totalMemoryMb = 8_000, apiLevel = 25)

        assertEquals(PerformanceTier.LOW, decision.tier)
        assertEquals(MotionLevel.REDUCED, decision.motionLevel)
    }

    @Test
    fun midRam_usesNormalMotion() {
        val decision = DeviceTierEvaluator.evaluate(totalMemoryMb = 4_500, apiLevel = 33)

        assertEquals(PerformanceTier.MID, decision.tier)
        assertEquals(MotionLevel.NORMAL, decision.motionLevel)
    }

    @Test
    fun highRam_allowsFullMotion() {
        val decision = DeviceTierEvaluator.evaluate(totalMemoryMb = 8_000, apiLevel = 34)

        assertEquals(PerformanceTier.HIGH, decision.tier)
        assertEquals(MotionLevel.FULL, decision.motionLevel)
    }

    @Test
    fun lowTier_recommendsLowestGameQualityWithoutTouchingTheGame() {
        val recommendations = GameSettingsAdvisor.forTier(PerformanceTier.LOW)

        assertTrue(recommendations.any { it.setting == "Calidad gráfica" })
        assertTrue(recommendations.any { it.value.contains("Suave") })
        assertTrue(recommendations.none { it.setting.contains("textura", ignoreCase = true) })
    }
}
