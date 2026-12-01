package com.sielza.optimizer.android.domain.resolution

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResolutionCalculatorTest {

    private val current = DisplayState(widthPx = 1080, heightPx = 2400, densityDpi = 480, refreshRateHz = 60f)
    private val baseInput = ResolutionLabInput(current = current)

    @Test
    fun originalOption_usaEstadoObservadoCuandoNoHayOriginalFisico() {
        val option = ResolutionCalculator.originalOption(baseInput)

        assertEquals(ResolutionMode.ORIGINAL, option.mode)
        assertEquals(1080, option.widthPx)
        assertEquals(2400, option.heightPx)
        assertEquals(480, option.densityDpi)
        assertTrue(option.reason.contains("observado", ignoreCase = true))
    }

    @Test
    fun originalOption_prefiereOriginalConocido() {
        val input = baseInput.copy(original = DisplayState(720, 1560, 320))
        val option = ResolutionCalculator.originalOption(input)

        assertEquals(720, option.widthPx)
        assertEquals(1560, option.heightPx)
        assertEquals(320, option.densityDpi)
    }

    @Test
    fun reducedOptions_mantienenRelacionDeAspecto() {
        val options = ResolutionCalculator.reducedOptions(current)

        assertTrue(options.isNotEmpty())
        options.forEach { option ->
            assertEquals(ResolutionMode.REDUCED, option.mode)
            assertTrue(option.sameAspectRatio)
            assertTrue(option.widthPx < current.widthPx)
            assertTrue(option.heightPx < current.heightPx)
            assertEquals(current.densityDpi, option.densityDpi)
        }
    }

    @Test
    fun stretchedOptions_sonExperimentalesYBloqueadas() {
        val options = ResolutionCalculator.stretchedOptions(current)

        assertTrue(options.isNotEmpty())
        options.forEach { option ->
            assertEquals(ResolutionMode.STRETCHED, option.mode)
            assertEquals(ResolutionCompatibility.BLOCKED, option.compatibility)
            assertEquals(ResolutionRisk.ALTO, option.risk)
            assertTrue(option.warning.contains("No prometemos ventaja competitiva"))
            assertTrue(option.warning.contains("No modifica el juego"))
        }
    }

    @Test
    fun dpiOptions_incluyenDensidadActualYVariantes() {
        val options = ResolutionCalculator.dpiOptions(current)

        assertTrue(options.any { it.densityDpi == 480 && it.compatibility == ResolutionCompatibility.COMPATIBLE })
        assertTrue(options.any { it.densityDpi != 480 && it.mode == ResolutionMode.DPI })
    }

    @Test
    fun applyGate_rechazaSinShizuku() {
        val option = ResolutionCalculator.reducedOptions(current).first()
        val gate = ResolutionCalculator.applyGate(baseInput.copy(shizukuReady = false, rollbackVerifiedOnLab = true), option)

        assertFalse(gate.canApply)
        assertTrue(gate.reason.contains("Shizuku"))
    }

    @Test
    fun applyGate_rechazaSinRollbackVerificado() {
        val option = ResolutionCalculator.reducedOptions(current).first()
        val gate = ResolutionCalculator.applyGate(baseInput.copy(shizukuReady = true, rollbackVerifiedOnLab = false), option)

        assertFalse(gate.canApply)
        assertTrue(gate.reason.contains("Rollback no verificado"))
    }

    @Test
    fun applyGate_rechazaDispositivoDePruebasProtegido() {
        val option = ResolutionCalculator.reducedOptions(current).first()
        val gate = ResolutionCalculator.applyGate(
            baseInput.copy(shizukuReady = true, rollbackVerifiedOnLab = true, protectedTestDevice = true),
            option,
        )

        assertFalse(gate.canApply)
        assertTrue(gate.reason.contains("protegido", ignoreCase = true))
    }

    @Test
    fun applyGate_rechazaOpcionBloqueada() {
        val option = ResolutionCalculator.stretchedOptions(current).first()
        val gate = ResolutionCalculator.applyGate(baseInput.copy(shizukuReady = true, rollbackVerifiedOnLab = true), option)

        assertFalse(gate.canApply)
        assertTrue(gate.reason.isNotBlank())
    }

    @Test
    fun applyGate_rechazaValoresInvalidos() {
        val option = ResolutionCalculator.reducedOptions(current).first().copy(widthPx = 0, heightPx = -1)
        val gate = ResolutionCalculator.applyGate(baseInput.copy(shizukuReady = true, rollbackVerifiedOnLab = true), option)

        assertFalse(gate.canApply)
        assertTrue(gate.reason.contains("inválidos", ignoreCase = true))
    }

    @Test
    fun applyGate_permiteSoloCuandoTodoEstaVerificado() {
        val option = ResolutionCalculator.reducedOptions(current).first()
        val gate = ResolutionCalculator.applyGate(baseInput.copy(shizukuReady = true, rollbackVerifiedOnLab = true), option)

        assertTrue(gate.canApply)
    }

    @Test
    fun isValidResolution_rechazaFueraDeRango() {
        assertFalse(ResolutionCalculator.isValidResolution(319, 720))
        assertFalse(ResolutionCalculator.isValidResolution(720, 5000))
        assertTrue(ResolutionCalculator.isValidResolution(720, 1280))
    }

    @Test
    fun reducedOptions_usanMismoFactorParaAnchoYAlto() {
        val base = DisplayState(1080, 2400, 480)
        val options = ResolutionCalculator.reducedOptions(base)

        assertTrue(options.isNotEmpty())
        options.forEach { option ->
            val factor = option.scaleFactor ?: 1f
            assertEquals(base.widthPx * factor, option.widthPx.toFloat(), 1f)
            assertEquals(base.heightPx * factor, option.heightPx.toFloat(), 1f)
            assertEquals(base.densityDpi, option.densityDpi)
            assertTrue(option.sameAspectRatio)
        }
    }

    @Test
    fun reducedOptions_seGeneranDesdeLaBaseDeCadaDispositivo() {
        val phoneA = ResolutionCalculator.reducedOptions(DisplayState(1080, 2400, 480))
        val phoneB = ResolutionCalculator.reducedOptions(DisplayState(720, 1560, 320))

        assertTrue(phoneA.first().widthPx != phoneB.first().widthPx)
        assertTrue(phoneA.first().heightPx != phoneB.first().heightPx)
    }

    @Test
    fun stretchedOptions_sonCambioDeRelacionNoReduccionProporcional() {
        val base = DisplayState(1080, 2400, 480)

        val options = ResolutionCalculator.stretchedOptions(base)

        assertTrue(options.isNotEmpty())
        options.forEach { option ->
            assertFalse(option.sameAspectRatio)
            assertEquals(ResolutionMode.STRETCHED, option.mode)
            assertEquals(ResolutionCompatibility.BLOCKED, option.compatibility)
            assertTrue(option.reason.contains("relación de aspecto", ignoreCase = true))
        }
    }

    @Test
    fun buildOptions_devuelveVacioSiLaBaseNoEsValida() {
        val input = ResolutionLabInput(current = DisplayState(0, 0, 0))

        assertTrue(ResolutionCalculator.buildOptions(input).isEmpty())
    }

    @Test
    fun applyGate_rechazaBaseNoDisponible() {
        val option = ResolutionCalculator.reducedOptions(current).first()
        val input = baseInput.copy(current = DisplayState(0, 0, 0))

        val gate = ResolutionCalculator.applyGate(input, option)

        assertFalse(gate.canApply)
        assertTrue(gate.reason.contains("No disponible", ignoreCase = true))
    }
}
