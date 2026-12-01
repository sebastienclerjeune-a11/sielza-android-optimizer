package com.sielza.optimizer.android.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolAdvisorsTest {

    @Test
    fun launcherNuncaSeCambiaAutomaticamente() {
        val advice = LauncherAdvisor.build("Launcher de prueba", 2_048L, 400L)
        assertTrue(advice.any { it.detail.contains("no lo cambia") })
        assertTrue(advice.any { it.title.contains("poca RAM") })
        assertTrue(advice.any { it.detail.contains("No uses limpiadores de RAM") })
    }

    @Test
    fun verificacionPreJuegoNoTocaElJuego() {
        val steps = FreeFirePrepAdvisor.build(
            gameDetected = true,
            thermalLabel = "Ligero",
            availableMemoryMb = 900L,
            totalMemoryMb = 3_000L,
            powerSave = true,
            notificationPolicyAccess = false,
            activeHzKnown = false,
        )

        assertEquals(7, steps.size)
        assertTrue(steps.any { it.title == "Estado térmico" })
        assertTrue(steps.any { it.title == "Notificaciones (DND)" })
        assertTrue(steps.last().detail.contains("No modifica archivos ni APK"))
        steps.forEach { step ->
            assertFalse(step.detail.contains("sensibilidad", ignoreCase = true))
            assertFalse(step.detail.contains("antitrampa", ignoreCase = true))
        }
    }

    @Test
    fun sinJuegoSeExplicaEstado() {
        val steps = FreeFirePrepAdvisor.build(
            gameDetected = false,
            thermalLabel = "No disponible",
            availableMemoryMb = 0L,
            totalMemoryMb = 0L,
            powerSave = false,
            notificationPolicyAccess = true,
            activeHzKnown = true,
        )
        assertTrue(steps.first().detail.contains("No detectado"))
    }
}
