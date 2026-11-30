package com.sielza.optimizer.android.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfilePlannerTest {

    @Test
    fun basicDevice_includesOnlySafeActionsAndSkipsTheRestWithReasons() {
        val capabilities = CapabilityEvaluator.evaluate(
            DeviceCapabilitiesInput(
                apiLevel = 33,
                totalMemoryMb = 3_800,
                refreshRatesHz = listOf(60f),
                notificationPolicyAccessGranted = true,
            )
        )

        val plan = ProfilePlanner.buildPlan(capabilities)

        assertEquals(listOf("A01", "A02"), plan.included.map { it.id })
        assertFalse(plan.isEmpty)
        assertEquals(
            setOf("A03", "A04", "A05", "A07"),
            plan.skipped.map { it.action.id }.toSet(),
        )
        assertTrue(
            plan.skipped.first { it.action.id == "A03" }
                .reason.contains("Shizuku"),
        )
    }

    @Test
    fun noNotificationAccess_dndIsSkippedAndMonitorRemains() {
        val capabilities = CapabilityEvaluator.evaluate(
            DeviceCapabilitiesInput(apiLevel = 33, totalMemoryMb = 4_000)
        )

        val plan = ProfilePlanner.buildPlan(capabilities)

        assertEquals(listOf("A02"), plan.included.map { it.id })
        assertTrue(
            plan.skipped.first { it.action.id == "A01" }
                .reason.contains("permiso"),
        )
    }

    @Test
    fun lowRam_suggestionIsRecommendationNotAutomaticApplication() {
        val suggestion = CapabilityEvaluator.suggestProfile(
            DeviceCapabilitiesInput(apiLevel = 33, totalMemoryMb = 3_000)
        )

        assertEquals(ProfileMode.RENDIMIENTO, suggestion.mode)
        assertTrue(suggestion.reason.contains("no la aplica automáticamente"))
    }

    @Test
    fun midRam_suggestsBalancedProfile() {
        val suggestion = CapabilityEvaluator.suggestProfile(
            DeviceCapabilitiesInput(apiLevel = 33, totalMemoryMb = 4_500)
        )

        assertEquals(ProfileMode.EQUILIBRADO, suggestion.mode)
        assertTrue(suggestion.reason.contains("no la aplica automáticamente"))
    }

    @Test
    fun everyAction_hasMandatoryDocumentationFields() {
        ActionCatalog.all.forEach { action ->
            assertTrue(action.id.isNotBlank())
            assertTrue(action.name.isNotBlank())
            assertTrue(action.whatChanges.isNotBlank())
            assertTrue(action.whyItHelps.isNotBlank())
            assertTrue(action.permissions.isNotEmpty())
            assertTrue(action.compatibility.isNotBlank())
            assertTrue(action.metricToWatch.isNotBlank())
            assertTrue(action.revert.isNotBlank())
        }
    }
}
