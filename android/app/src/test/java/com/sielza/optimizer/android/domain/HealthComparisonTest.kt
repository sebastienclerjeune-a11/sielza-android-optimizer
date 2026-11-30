package com.sielza.optimizer.android.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthComparisonTest {

    @Test
    fun identicalReadings_areNotNotable() {
        val metrics = HealthMetrics(
            availableMemoryMb = 2_000.0,
            batteryPercent = 80.0,
            batteryTemperatureC = 32.0,
            thermalStatus = 0.0,
        )

        val deltas = HealthComparison.compare(metrics, metrics)

        assertEquals(4, deltas.size)
        assertTrue(deltas.all { !it.notable })
        assertFalse(HealthComparison.hasNotableChange(deltas))
    }

    @Test
    fun smallChangesWithinTolerance_areNotNotable() {
        val before = HealthMetrics(2_000.0, 80.0, 32.0, 0.0)
        val after = HealthMetrics(2_050.0, 81.0, 32.5, 0.0)

        val deltas = HealthComparison.compare(before, after)

        assertFalse("RAM 2,5 % está dentro del 5 %", deltas.first { it.name == "RAM disponible" }.notable)
        assertFalse(deltas.first { it.name == "Batería" }.notable)
        assertFalse(deltas.first { it.name == "Temperatura de batería" }.notable)
        assertFalse(HealthComparison.hasNotableChange(deltas))
    }

    @Test
    fun temperatureRiseAboveTolerance_isNotable() {
        val before = HealthMetrics(2_000.0, 80.0, 32.0, 0.0)
        val after = before.copy(batteryTemperatureC = 34.5)

        val deltas = HealthComparison.compare(before, after)

        assertTrue(deltas.first { it.name == "Temperatura de batería" }.notable)
        assertTrue(HealthComparison.hasNotableChange(deltas))
    }

    @Test
    fun bigRamDrop_isNotable() {
        val before = HealthMetrics(2_000.0, 80.0, 32.0, 0.0)
        val after = before.copy(availableMemoryMb = 1_700.0)

        val delta = HealthComparison.compare(before, after).first { it.name == "RAM disponible" }

        assertTrue(delta.notable)
        assertEquals(-300.0, delta.change, 0.001)
    }

    @Test
    fun unavailableMetrics_areOmitted() {
        val before = HealthMetrics(null, null, null, null)
        val after = HealthMetrics(1_000.0, 50.0, 30.0, 0.0)

        assertTrue(HealthComparison.compare(before, after).isEmpty())
    }

    @Test
    fun thermalLabel_traduceNivelesDeAndroid() {
        assertEquals("Sin estrés", HealthComparison.thermalLabel(0.0))
        assertEquals("Ligero", HealthComparison.thermalLabel(1.0))
        assertEquals("Moderado", HealthComparison.thermalLabel(2.0))
        assertEquals("Severo", HealthComparison.thermalLabel(3.0))
        assertEquals("Crítico", HealthComparison.thermalLabel(4.0))
        assertEquals("Emergencia", HealthComparison.thermalLabel(5.0))
        assertEquals("Apagado", HealthComparison.thermalLabel(6.0))
        assertEquals("Nivel 9", HealthComparison.thermalLabel(9.0))
    }
}
