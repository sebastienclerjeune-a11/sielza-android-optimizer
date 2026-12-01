package com.sielza.optimizer.android.core.detection

import java.io.File

/** Información de kernel y CPU. Solo lectura; si Android no expone un dato, se marca "No disponible". */
data class SystemInfoSnapshot(
    val kernelVersion: String,
    val primaryAbi: String,
    val supportedAbis: String,
    val cpuCores: Int,
    val cpuGovernor: String,
    val governorVisible: Boolean,
    val note: String,
)

class SystemInfoDetector {

    fun detect(primaryAbi: String, supportedAbis: String, cpuCores: Int): SystemInfoSnapshot {
        val kernel = readFirstLine("/proc/version")
            ?: System.getProperty("os.version")?.takeIf { it.isNotBlank() }
            ?: "No disponible"

        val governor = readFirstLine(GOVERNOR_PATH)
        return SystemInfoSnapshot(
            kernelVersion = kernel,
            primaryAbi = primaryAbi.ifBlank { "No disponible" },
            supportedAbis = supportedAbis.ifBlank { "No disponible" },
            cpuCores = cpuCores,
            cpuGovernor = governor ?: "No disponible",
            governorVisible = governor != null,
            note = "Sielza no escribe en sysfs. No modifica gobernadores, frecuencias, voltajes, " +
                "limites térmicos ni schedulers. Los gobernadores solo se muestran si el sistema permite leerlos.",
        )
    }

    private fun readFirstLine(path: String): String? = try {
        File(path).bufferedReader().useLines { lines ->
            lines.firstOrNull()?.trim()?.takeIf { it.isNotBlank() && it.length <= MAX_LENGTH }
        }
    } catch (_: Throwable) {
        null
    }

    private companion object {
        const val GOVERNOR_PATH = "/sys/devices/system/cpu/cpu0/cpufreq/scaling_governor"
        const val MAX_LENGTH = 512
    }
}
