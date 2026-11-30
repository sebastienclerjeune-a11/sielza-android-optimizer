package com.sielza.optimizer.android.domain

import com.sielza.optimizer.android.domain.Capability.ANIMACIONES_SISTEMA
import com.sielza.optimizer.android.domain.Capability.DND
import com.sielza.optimizer.android.domain.Capability.FPS_JUEGO
import com.sielza.optimizer.android.domain.Capability.MONITOR_SALUD
import com.sielza.optimizer.android.domain.Capability.PERFILES_JUEGO
import com.sielza.optimizer.android.domain.Capability.REFRESH_RATE
import com.sielza.optimizer.android.domain.Capability.RESOLUCION_PANTALLA
import com.sielza.optimizer.android.domain.Capability.SHIZUKU
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CapabilityEvaluatorTest {

    @Test
    fun lowRamSingleRefreshRate_getsMonitorAndDndButNotRefreshOrShizuku() {
        val capabilities = CapabilityEvaluator.evaluate(
            DeviceCapabilitiesInput(
                apiLevel = 33,
                totalMemoryMb = 3_800,
                refreshRatesHz = listOf(60f),
                notificationPolicyAccessGranted = true,
            )
        )

        assertTrue(capabilities.isAvailable(MONITOR_SALUD))
        assertTrue(capabilities.isAvailable(DND))
        assertFalse(capabilities.isAvailable(REFRESH_RATE))
        assertEquals(
            "El sistema no expone varios modos de refresco.",
            capabilities.reason(REFRESH_RATE),
        )
        assertFalse(capabilities.isAvailable(SHIZUKU))
        assertFalse(capabilities.isAvailable(ANIMACIONES_SISTEMA))
        assertFalse(capabilities.isAvailable(FPS_JUEGO))
    }

    @Test
    fun sixGbWith90HzAndShizuku_enablesRefreshAndAnimationsButNotGameFps() {
        val input = DeviceCapabilitiesInput(
            apiLevel = 34,
            totalMemoryMb = 6_000,
            refreshRatesHz = listOf(60f, 90f),
            shizukuReady = true,
            notificationPolicyAccessGranted = true,
        )

        val capabilities = CapabilityEvaluator.evaluate(input)

        assertTrue(capabilities.isAvailable(REFRESH_RATE))
        assertTrue(capabilities.isAvailable(ANIMACIONES_SISTEMA))
        assertTrue(capabilities.isAvailable(SHIZUKU))
        assertFalse("FPS requiere spike validado", capabilities.isAvailable(FPS_JUEGO))

        val afterSpike = CapabilityEvaluator.evaluate(input.copy(gameFpsSpikeValidated = true))
        assertTrue("Con spike validado se habilita como experimental", afterSpike.isAvailable(FPS_JUEGO))
    }

    @Test
    fun withoutShizuku_advancedActionsAreUnavailableWithReason() {
        val capabilities = CapabilityEvaluator.evaluate(
            DeviceCapabilitiesInput(
                apiLevel = 35,
                totalMemoryMb = 8_000,
                refreshRatesHz = listOf(60f, 120f),
            )
        )

        assertTrue(capabilities.reason(ANIMACIONES_SISTEMA)!!.contains("Shizuku"))
        assertTrue(capabilities.reason(REFRESH_RATE)!!.contains("Shizuku"))
        assertTrue(capabilities.reason(FPS_JUEGO)!!.contains("spike"))
    }

    @Test
    fun withoutGame_gameProfilesAreUnavailable() {
        val withoutGame = CapabilityEvaluator.evaluate(
            DeviceCapabilitiesInput(apiLevel = 33, totalMemoryMb = 4_000)
        )
        assertFalse(withoutGame.isAvailable(PERFILES_JUEGO))
        assertTrue(withoutGame.reason(PERFILES_JUEGO)!!.contains("Free Fire"))

        val withFreeFireMax = CapabilityEvaluator.evaluate(
            DeviceCapabilitiesInput(
                apiLevel = 33,
                totalMemoryMb = 4_000,
                freeFireMaxInstalled = true,
            )
        )
        assertTrue(withFreeFireMax.isAvailable(PERFILES_JUEGO))
    }

    @Test
    fun unknownModel_doesNotBlockCapabilities() {
        // DeviceCapabilitiesInput no tiene campo de modelo: se decide por capacidades,
        // nunca por una lista de modelos (COMPATIBILIDAD.md).
        val capabilities = CapabilityEvaluator.evaluate(
            DeviceCapabilitiesInput(apiLevel = 33, totalMemoryMb = 4_000)
        )

        assertEquals(
            listOf(MONITOR_SALUD),
            capabilities.availableCapabilities(),
        )
    }

    @Test
    fun resolutionChange_requiresShizukuAndKnownDisplay() {
        val withoutShizuku = CapabilityEvaluator.evaluate(
            DeviceCapabilitiesInput(
                apiLevel = 33,
                totalMemoryMb = 4_000,
                displayResolutionKnown = true,
            )
        )
        assertFalse(withoutShizuku.isAvailable(RESOLUCION_PANTALLA))
        assertTrue(withoutShizuku.reason(RESOLUCION_PANTALLA)!!.contains("Shizuku"))

        val withShizuku = CapabilityEvaluator.evaluate(
            DeviceCapabilitiesInput(
                apiLevel = 33,
                totalMemoryMb = 4_000,
                displayResolutionKnown = true,
                shizukuReady = true,
            )
        )
        assertTrue(withShizuku.isAvailable(RESOLUCION_PANTALLA))

        val unknownDisplay = CapabilityEvaluator.evaluate(
            DeviceCapabilitiesInput(
                apiLevel = 33,
                totalMemoryMb = 4_000,
                displayResolutionKnown = false,
                shizukuReady = true,
            )
        )
        assertFalse(unknownDisplay.isAvailable(RESOLUCION_PANTALLA))
        assertTrue(unknownDisplay.reason(RESOLUCION_PANTALLA)!!.contains("resolución"))
    }

    @Test
    fun dndRequiresNotificationPolicyAccess() {
        val withoutAccess = CapabilityEvaluator.evaluate(
            DeviceCapabilitiesInput(apiLevel = 33, totalMemoryMb = 4_000)
        )
        assertFalse(withoutAccess.isAvailable(DND))
        assertTrue(
            withoutAccess.reason(DND)!!.contains("política de notificaciones"),
        )
    }
}
