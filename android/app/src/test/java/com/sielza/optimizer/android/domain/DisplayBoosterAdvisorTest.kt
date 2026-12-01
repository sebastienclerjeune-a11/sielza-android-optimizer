package com.sielza.optimizer.android.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DisplayBoosterAdvisorTest {

    @Test
    fun separaHzActivoDeModosSoportados() {
        val report = DisplayBoosterAdvisor.build(
            activeHz = 60f,
            modes = listOf(
                DisplayModeValue(1080, 2400, 60f),
                DisplayModeValue(1080, 2400, 90f),
                DisplayModeValue(1080, 2400, 90f),
            ),
            powerSave = false,
        )

        assertEquals("60 Hz", report.activeHzText)
        assertEquals("60 Hz / 90 Hz", report.supportedHzText)
        assertEquals(listOf("1080 × 2400 · 60 Hz", "1080 × 2400 · 90 Hz"), report.modeLines)
    }

    @Test
    fun noDisponibleCuandoAndroidNoExponeDatos() {
        val report = DisplayBoosterAdvisor.build(activeHz = null, modes = emptyList(), powerSave = false)
        assertEquals("No disponible", report.activeHzText)
        assertEquals("No disponible", report.supportedHzText)
        assertEquals(listOf("No disponible"), report.modeLines)
    }

    @Test
    fun ahorroDeEnergiaSeMuestraYNoSePrometenFps() {
        val report = DisplayBoosterAdvisor.build(
            activeHz = 120f,
            modes = listOf(DisplayModeValue(1080, 2400, 120f)),
            powerSave = true,
        )
        assertTrue(report.powerSaveText.contains("Ahorro de energía activo"))
        assertFalse(report.canChangeFromApp)
        assertTrue(report.warning.contains("FPS"))
        assertFalse(report.warning.contains("garantiza"))
        assertEquals(3, report.guide.size)
    }
}
