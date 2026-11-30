package com.sielza.optimizer.android.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthGaugeCalculatorTest {

    @Test
    fun ram_below15Percent_esPeligro() {
        val reading = HealthGaugeCalculator.ram(availableMb = 400, totalMb = 4_000)

        assertEquals(GaugeTone.DANGER, reading.tone)
        assertTrue(reading.displayValue.contains("libre"))
        assertTrue(reading.fraction in 0f..1f)
    }

    @Test
    fun ram_normal_esOk() {
        val reading = HealthGaugeCalculator.ram(availableMb = 2_000, totalMb = 4_000)

        assertEquals(GaugeTone.OK, reading.tone)
        assertEquals(0.5f, reading.fraction, 0.001f)
    }

    @Test
    fun ram_sinTotal_noInventaValor() {
        val reading = HealthGaugeCalculator.ram(availableMb = 500, totalMb = 0)

        assertEquals(GaugeTone.NEUTRAL, reading.tone)
        assertEquals("N/D", reading.displayValue)
    }

    @Test
    fun battery_cargandoSiempreOk() {
        val reading = HealthGaugeCalculator.battery(percent = 5, charging = true)

        assertEquals(GaugeTone.OK, reading.tone)
        assertTrue(reading.displayValue.contains("cargando"))
    }

    @Test
    fun battery_bajaSinCarga_esPeligro() {
        val reading = HealthGaugeCalculator.battery(percent = 10, charging = false)

        assertEquals(GaugeTone.DANGER, reading.tone)
    }

    @Test
    fun battery_porcentajeFueraDeRango_seRecorta() {
        val reading = HealthGaugeCalculator.battery(percent = 150, charging = false)

        assertEquals(1f, reading.fraction, 0.001f)
    }

    @Test
    fun storage_muyPocoLibre_esPeligro() {
        val reading = HealthGaugeCalculator.storage(freeMb = 200, totalMb = 64_000)

        assertEquals(GaugeTone.DANGER, reading.tone)
        assertTrue(reading.displayValue.contains("GB"))
    }

    @Test
    fun storage_conEspacio_esOk() {
        val reading = HealthGaugeCalculator.storage(freeMb = 20_480, totalMb = 64_000)

        assertEquals(GaugeTone.OK, reading.tone)
        assertEquals(0.32f, reading.fraction, 0.001f)
    }

    @Test
    fun storage_sinTotal_noInventaValor() {
        val reading = HealthGaugeCalculator.storage(freeMb = 5_000, totalMb = 0)

        assertEquals(GaugeTone.NEUTRAL, reading.tone)
        assertEquals("N/D", reading.displayValue)
    }

    @Test
    fun storage_totalNegativo_oLibreNegativo_noRompe() {
        val reading = HealthGaugeCalculator.storage(freeMb = -1, totalMb = 64_000)

        assertEquals(GaugeTone.NEUTRAL, reading.tone)
        assertTrue(reading.fraction.isFinite())
    }

    @Test
    fun temperature_caliente_esPeligroYSeRecorta() {
        val reading = HealthGaugeCalculator.temperature(70f)

        assertEquals(GaugeTone.DANGER, reading.tone)
        assertEquals(1f, reading.fraction, 0.001f)
    }

    @Test
    fun temperature_normal_esOk() {
        val reading = HealthGaugeCalculator.temperature(32f)

        assertEquals(GaugeTone.OK, reading.tone)
        assertTrue(reading.displayValue.contains("°C"))
    }

    @Test
    fun temperature_noDisponible_esNeutral() {
        val reading = HealthGaugeCalculator.temperature(null)

        assertEquals(GaugeTone.NEUTRAL, reading.tone)
        assertEquals("N/D", reading.displayValue)
    }

    @Test
    fun temperature_noFinita_noRompeElGauge() {
        listOf(Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY).forEach { value ->
            val reading = HealthGaugeCalculator.temperature(value)

            assertEquals(GaugeTone.NEUTRAL, reading.tone)
            assertEquals("N/D", reading.displayValue)
            assertTrue(reading.fraction.isFinite())
        }
    }
}
