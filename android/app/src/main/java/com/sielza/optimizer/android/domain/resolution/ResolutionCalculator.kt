package com.sielza.optimizer.android.domain.resolution

import kotlin.math.max
import kotlin.math.roundToInt

object ResolutionCalculator {

    private val REDUCED_FACTORS = listOf(0.9f, 0.85f, 0.8f, 0.75f, 0.7f)
    private val DPI_FACTORS = listOf(0.85f, 0.9f, 1f, 1.1f)
    private const val MIN_DIMENSION = 320

    fun buildOptions(input: ResolutionLabInput): List<ResolutionOption> {
        val current = input.current
        if (!current.isValid) return emptyList()

        val options = mutableListOf<ResolutionOption>()
        options += originalOption(input)
        options += reducedOptions(current)
        options += stretchedOptions(current)
        options += dpiOptions(current)
        return options
    }

    fun originalOption(input: ResolutionLabInput): ResolutionOption {
        val base = input.original ?: input.current
        val knownOriginal = input.original != null
        return ResolutionOption(
            id = "original",
            mode = ResolutionMode.ORIGINAL,
            label = if (knownOriginal) "Original / por defecto" else "Estado actual observado",
            widthPx = base.widthPx,
            heightPx = base.heightPx,
            densityDpi = base.densityDpi,
            compatibility = ResolutionCompatibility.COMPATIBLE,
            risk = ResolutionRisk.BAJO,
            reason = if (knownOriginal) {
                "Restaura los valores originales conocidos."
            } else {
                "Android no expone la resolución física original por esta vía; se muestra el estado actual observado."
            },
            expectedEffect = "Vuelve a la configuración base conocida. La restauración real requiere ejecución verificada.",
            warning = "",
            sameAspectRatio = true,
        )
    }

    fun reducedOptions(current: DisplayState): List<ResolutionOption> {
        if (!current.isValid) return emptyList()
        return REDUCED_FACTORS.mapNotNull { factor ->
            // Mismo factor para ancho y alto: la proporción se conserva desde la base real del dispositivo.
            val w = max(MIN_DIMENSION, (current.widthPx * factor).roundToInt())
            val h = max(MIN_DIMENSION, (current.heightPx * factor).roundToInt())
            if (w >= current.widthPx || h >= current.heightPx) return@mapNotNull null
            if (!isValidResolution(w, h)) return@mapNotNull null
            ResolutionOption(
                id = "reduced_${factor}",
                mode = ResolutionMode.REDUCED,
                label = "${(factor * 100).roundToInt()}% · ${w}x${h}",
                widthPx = w,
                heightPx = h,
                densityDpi = current.densityDpi,
                compatibility = ResolutionCompatibility.EXPERIMENTAL,
                risk = ResolutionRisk.MEDIO,
                reason = "Mantiene la relación de aspecto actual y reduce la carga de renderizado del sistema.",
                expectedEffect = "Puede reducir carga gráfica/calor; no garantiza más FPS ni mejor jugabilidad.",
                warning = "Experimental. Verifica legibilidad y restaura si algo se ve mal.",
                sameAspectRatio = true,
                scaleFactor = factor,
            )
        }.distinctBy { "${it.widthPx}x${it.heightPx}" }
    }

    fun stretchedOptions(current: DisplayState): List<ResolutionOption> {
        if (!current.isValid) return emptyList()
        // Solo estudio/visualización: bloqueado por política y seguridad.
        val targets = listOf(
            16f / 9f to "16:9 estirada",
            4f / 3f to "4:3 estirada",
        )
        return targets.mapNotNull { (ratio, name) ->
            val h = even(max(MIN_DIMENSION, (current.widthPx / ratio).roundToInt()))
            val w = even((h * ratio).roundToInt())
            if (!isValidResolution(w, h)) return@mapNotNull null
            // Si la proporción ya coincide, no es un cambio de relación de aspecto: no se ofrece aquí.
            if (kotlin.math.abs((w.toFloat() / h.toFloat()) - current.aspectRatio) < 0.01f) {
                return@mapNotNull null
            }
            ResolutionOption(
                id = "stretched_${name.substringBefore(" ")}",
                mode = ResolutionMode.STRETCHED,
                label = "$name · ${w}x${h}",
                widthPx = w,
                heightPx = h,
                densityDpi = current.densityDpi,
                compatibility = ResolutionCompatibility.BLOCKED,
                risk = ResolutionRisk.ALTO,
                reason = "Cambio de relación de aspecto para estudio de Free Fire. Puede deformar, recortar o alterar la interfaz.",
                expectedEffect = "Sin efecto aplicado. Solo muestra una configuración de estudio.",
                warning = "No prometemos ventaja competitiva ni mejora garantizada. No modifica el juego. Bloqueado hasta revisión de políticas y rollback verificado.",
                sameAspectRatio = false,
            )
        }
    }

    fun dpiOptions(current: DisplayState): List<ResolutionOption> {
        return DPI_FACTORS.map { factor ->
            val dpi = max(120, (current.densityDpi * factor).roundToInt())
            val isCurrent = factor == 1f
            ResolutionOption(
                id = "dpi_${dpi}",
                mode = ResolutionMode.DPI,
                label = if (isCurrent) "DPI actual · $dpi" else "${(factor * 100).roundToInt()}% · $dpi dpi",
                widthPx = current.widthPx,
                heightPx = current.heightPx,
                densityDpi = dpi,
                compatibility = if (isCurrent) ResolutionCompatibility.COMPATIBLE else ResolutionCompatibility.EXPERIMENTAL,
                risk = if (isCurrent) ResolutionRisk.BAJO else ResolutionRisk.MEDIO,
                reason = if (isCurrent) {
                    "Densidad actual detectada."
                } else {
                    "Cambiar la densidad afecta el tamaño de la interfaz; puede mejorar legibilidad o espacio."
                },
                expectedEffect = if (isCurrent) "Sin cambio." else "Cambia la escala de UI. No cambia FPS del juego.",
                warning = if (isCurrent) "" else "Experimental. Verifica que la UI siga siendo usable antes de confirmar.",
                sameAspectRatio = true,
            )
        }.distinctBy { it.densityDpi }
    }

    fun applyGate(input: ResolutionLabInput, option: ResolutionOption?): ResolutionApplyGate {
        if (option == null) return ResolutionApplyGate(false, "Selecciona una opción válida.")
        if (!input.current.isValid) {
            return ResolutionApplyGate(false, "No disponible: no se pudo leer el estado de este dispositivo.")
        }
        if (input.protectedTestDevice) {
            return ResolutionApplyGate(false, "Dispositivo de laboratorio protegido por flag explícito: no se permite aplicar cambios.")
        }
        if (option.compatibility == ResolutionCompatibility.BLOCKED) {
            return ResolutionApplyGate(false, option.warning.ifBlank { "Opción bloqueada por seguridad/política." })
        }
        if (!option.sameAspectRatio && option.mode == ResolutionMode.REDUCED) {
            return ResolutionApplyGate(false, "Las resoluciones reducidas deben mantener la relación de aspecto.")
        }
        if (!isValidResolution(option.widthPx, option.heightPx) || option.densityDpi <= 0) {
            return ResolutionApplyGate(false, "Valores de resolución/densidad inválidos.")
        }
        if (!input.shizukuReady) {
            return ResolutionApplyGate(false, "Requiere Shizuku activo con permiso concedido.")
        }
        if (!input.rollbackVerifiedOnLab) {
            return ResolutionApplyGate(false, "Rollback no verificado en dispositivo de laboratorio. Función deshabilitada hasta verificar reversión.")
        }
        return ResolutionApplyGate(true, "Listo para aplicar con confirmación explícita y rollback.")
    }

    fun isValidResolution(widthPx: Int, heightPx: Int): Boolean {
        return widthPx in 320..4096 && heightPx in 320..4096
    }

    private fun even(value: Int): Int = if (value % 2 == 0) value else value - 1
}
