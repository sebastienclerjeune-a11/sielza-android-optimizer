package com.sielza.optimizer.android.core.detection

import com.sielza.optimizer.android.domain.resolution.DisplayState
import com.sielza.optimizer.android.domain.resolution.ResolutionCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Fixtures con resoluciones concretas: SOLO pruebas. La producción no contiene
 * ninguno de estos valores como base predeterminada.
 */
class DisplayFactsMapperTest {

    @Test
    fun modoActivoPrevaleceSobreVentanaLogica() {
        val facts = DeviceDisplayFacts(
            activeMode = DisplayModeInfo(1080, 2400, 60f),
            appWindow = PixelSize(360, 684),
            logicalDensityDpi = 480,
            activeRefreshRateHz = 60f,
        )

        val input = DisplayFactsMapper.toLabInput(facts)

        assertEquals(1080, input.current.widthPx)
        assertEquals(2400, input.current.heightPx)
        assertEquals(480, input.current.densityDpi)
        assertEquals("Modo activo detectado", input.baseSource)
    }

    @Test
    fun sinModoActivoUsaVentanaLogicaYLoEtiqueta() {
        val facts = DeviceDisplayFacts(
            appWindow = PixelSize(720, 1560),
            logicalDensityDpi = 320,
        )

        val input = DisplayFactsMapper.toLabInput(facts)

        assertEquals(720, input.current.widthPx)
        assertEquals(1560, input.current.heightPx)
        assertEquals("Ventana lógica de la app", input.baseSource)
    }

    @Test
    fun sinDatosFiablesDevuelveNoDisponibleYNoGeneraOpciones() {
        val input = DisplayFactsMapper.toLabInput(DeviceDisplayFacts())

        assertFalse(input.current.isValid)
        assertEquals("No disponible", input.baseSource)
        assertTrue(ResolutionCalculator.buildOptions(input).isEmpty())
    }

    @Test
    fun pixelesYDpSonConceptosDistintos() {
        assertEquals("1080 × 2400", PixelSize(1080, 2400).label())
        assertEquals("480 dpi", (480).dpiLabel())
        assertEquals("120 Hz", (120f).hzLabel())
        assertEquals("No disponible", PixelSize(null, null).label())
        assertEquals("No disponible", (0).dpiLabel())
    }

    @Test
    fun redeteccionConOtroDispositivoCambiaLaBaseDelLab() {
        val first = DisplayFactsMapper.toLabInput(
            DeviceDisplayFacts(
                activeMode = DisplayModeInfo(1080, 2400, 60f),
                logicalDensityDpi = 480,
            ),
        )
        val second = DisplayFactsMapper.toLabInput(
            DeviceDisplayFacts(
                activeMode = DisplayModeInfo(720, 1560, 90f),
                logicalDensityDpi = 320,
            ),
        )

        assertEquals(1080, first.current.widthPx)
        assertEquals(720, second.current.widthPx)
        assertEquals(480, first.current.densityDpi)
        assertEquals(320, second.current.densityDpi)
        assertEquals(90f, second.current.refreshRateHz, 0.01f)
        assertFalse(first.current == second.current)
    }

    @Test
    fun modosSoportadosSeTraducenAHzDistintos() {
        val facts = DeviceDisplayFacts(
            activeMode = DisplayModeInfo(1080, 2400, 120f),
            supportedModes = listOf(
                DisplayModeInfo(1080, 2400, 60f),
                DisplayModeInfo(1080, 2400, 120f),
                DisplayModeInfo(1080, 2400, 120f),
            ),
        )

        val input = DisplayFactsMapper.toLabInput(facts)

        assertEquals(listOf(60f, 120f), input.supportedRefreshRatesHz)
        assertEquals(120f, input.current.refreshRateHz, 0.01f)
    }

    @Test
    fun panelNativoNoSeInventaCuandoAndroidNoLoExpone() {
        val facts = DeviceDisplayFacts(
            activeMode = DisplayModeInfo(1080, 2400, 60f),
            nativePanel = null,
        )

        val input = DisplayFactsMapper.toLabInput(facts)

        assertNull(facts.nativePanel)
        assertEquals(1080, input.current.widthPx)
        assertEquals("No disponible", facts.nativePanel.label())
    }

    @Test
    fun seleccionManualEligeSoloBasesDetectadasEnElDispositivo() {
        val facts = DeviceDisplayFacts(
            activeMode = DisplayModeInfo(1080, 2400, 60f),
            appWindow = PixelSize(720, 1560),
            logicalDensityDpi = 480,
            activeRefreshRateHz = 60f,
            supportedModes = listOf(DisplayModeInfo(900, 2000, 90f)),
        )
        val options = DisplayFactsMapper.baseOptions(facts)
        assertEquals(3, options.size)
        assertTrue(options.any { it.id == "active" })
        assertTrue(options.any { it.id == "window" })
        assertTrue(options.any { it.id == "mode_0" })

        val selected = DisplayFactsMapper.toLabInput(facts, "window")
        assertEquals(720, selected.current.widthPx)
        assertEquals(1560, selected.current.heightPx)
        assertEquals("Ventana lógica de la app", selected.baseSource)

        val mode = DisplayFactsMapper.toLabInput(facts, "mode_0")
        assertEquals(900, mode.current.widthPx)
        assertEquals(2000, mode.current.heightPx)
    }

    @Test
    fun seleccionManualInvalidaVuelveALaBaseDetectadaPorDefecto() {
        val facts = DeviceDisplayFacts(
            activeMode = DisplayModeInfo(1080, 2400, 60f),
            logicalDensityDpi = 480,
        )
        val input = DisplayFactsMapper.toLabInput(facts, "otro_dispositivo")
        assertEquals(1080, input.current.widthPx)
        assertEquals("Modo activo detectado", input.baseSource)
    }

    @Test
    fun sinBasesValidasLaSeleccionManualNoInventaValores() {
        val options = DisplayFactsMapper.baseOptions(DeviceDisplayFacts())
        assertTrue(options.isEmpty())
        assertFalse(DisplayFactsMapper.toLabInput(DeviceDisplayFacts(), "active").current.isValid)
    }
}
