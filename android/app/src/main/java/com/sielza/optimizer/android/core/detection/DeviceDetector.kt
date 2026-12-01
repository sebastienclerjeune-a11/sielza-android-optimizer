package com.sielza.optimizer.android.core.detection

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import android.view.Display
import android.view.WindowInsets
import android.view.WindowManager

class DeviceDetector(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    fun detect(): DeviceSnapshot {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        @SuppressLint("NewApi")
        activityManager.getMemoryInfo(memoryInfo)

        val displayFacts = readDisplayFacts()
        val storage = readStorage()

        return DeviceSnapshot(
            manufacturer = safeValue(Build.MANUFACTURER),
            brand = safeValue(Build.BRAND),
            model = safeValue(Build.MODEL),
            device = safeValue(Build.DEVICE),
            product = safeValue(Build.PRODUCT),
            androidRelease = safeValue(Build.VERSION.RELEASE),
            apiLevel = Build.VERSION.SDK_INT,
            totalMemoryMb = bytesToMb(memoryInfo.totalMem),
            availableMemoryMb = bytesToMb(memoryInfo.availMem),
            memoryThresholdMb = bytesToMb(memoryInfo.threshold),
            lowMemory = memoryInfo.lowMemory,
            refreshRatesHz = displayFacts.supportedModes
                .mapNotNull { it.refreshRateHz?.takeIf { hz -> hz > 0f && hz.isFinite() } }
                .distinct()
                .sorted(),
            shizukuPackageInstalled = isPackageInstalled(SHIZUKU_PACKAGE),
            breventPackageInstalled = isPackageInstalled(BREVENT_PACKAGE),
            freeFireInstalled = isPackageInstalled(FREE_FIRE_PACKAGE),
            freeFireMaxInstalled = isPackageInstalled(FREE_FIRE_MAX_PACKAGE),
            display = displayFacts,
            storageFreeMb = storage.first,
            storageTotalMb = storage.second,
            cpuCores = Runtime.getRuntime().availableProcessors(),
            refreshRateHz = displayFacts.activeRefreshRateHz ?: 0f,
            powerSaveMode = isPowerSaveMode(),
            supportedAbi = Build.SUPPORTED_ABIS.firstOrNull() ?: "No disponible",
        )
    }

    /**
     * Lee cada dato por separado. Si Android no lo expone, el campo queda null
     * y la UI muestra "No disponible". Nunca se usa una resolución de ejemplo.
     */
    @SuppressLint("NewApi")
    private fun readDisplayFacts(): DeviceDisplayFacts {
        val metrics = context.resources.displayMetrics
        var appWindow = PixelSize(metrics.widthPixels, metrics.heightPixels).takeIf { it.isValid }
        var contentArea: PixelSize? = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                val windowManager = context.getSystemService(WindowManager::class.java)
                val current = windowManager?.currentWindowMetrics
                if (current != null) {
                    val bounds = current.bounds
                    if (bounds.width() > 0 && bounds.height() > 0) {
                        appWindow = PixelSize(bounds.width(), bounds.height())
                    }
                    val insets = current.windowInsets.getInsets(WindowInsets.Type.systemBars())
                    val width = bounds.width() - insets.left - insets.right
                    val height = bounds.height() - insets.top - insets.bottom
                    if (width > 0 && height > 0) contentArea = PixelSize(width, height)
                }
            } catch (_: Throwable) {
                // Si WindowMetrics falla, se conserva el dato de resources y el área queda "No disponible".
            }
        }

        val display = runCatching {
            (context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager)
                ?.getDisplay(Display.DEFAULT_DISPLAY)
        }.getOrNull()

        return DeviceDisplayFacts(
            activeMode = readActiveMode(display),
            appWindow = appWindow,
            contentArea = contentArea,
            logicalDensityDpi = metrics.densityDpi.takeIf { it > 0 },
            activeRefreshRateHz = readCurrentRefreshRate(display),
            supportedModes = readSupportedModes(display),
            // Android no expone de forma verificable el panel físico nativo desde una app normal.
            nativePanel = null,
        )
    }

    /** A. Resolución del modo activo informado por Android (píxeles, no dp). */
    @SuppressLint("NewApi")
    private fun readActiveMode(display: Display?): DisplayModeInfo? {
        if (display == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return null
        return runCatching {
            val mode = display.mode
            val width = mode?.physicalWidth ?: 0
            val height = mode?.physicalHeight ?: 0
            if (width > 0 && height > 0) {
                DisplayModeInfo(width, height, mode?.refreshRate?.takeIf { it > 0f && it.isFinite() })
            } else {
                null
            }
        }.getOrNull()
    }

    /** Modos compatibles del display. No son "resoluciones disponibles para la app". */
    @SuppressLint("NewApi")
    private fun readSupportedModes(display: Display?): List<DisplayModeInfo> {
        if (display == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return emptyList()
        return runCatching {
            display.supportedModes
                .mapNotNull { mode ->
                    val width = mode.physicalWidth
                    val height = mode.physicalHeight
                    if (width > 0 && height > 0) {
                        DisplayModeInfo(width, height, mode.refreshRate.takeIf { it > 0f && it.isFinite() })
                    } else {
                        null
                    }
                }
                .distinctBy { "${it.widthPx}x${it.heightPx}@${it.refreshRateHz}" }
        }.getOrDefault(emptyList())
    }

    /** Frecuencia activa (Hz de pantalla). Nunca se presenta como FPS del juego. */
    private fun readCurrentRefreshRate(display: Display?): Float? {
        return runCatching {
            display?.refreshRate?.takeIf { it > 0f && it.isFinite() }
        }.getOrNull()
    }

    /** Espacio de la partición de datos (no de la tarjeta SD). Solo lectura. */
    private fun readStorage(): Pair<Long, Long> {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val free = bytesToMb(stat.availableBytes)
            val total = bytesToMb(stat.totalBytes)
            free to total
        } catch (_: Throwable) {
            0L to 0L
        }
    }

    private fun isPowerSaveMode(): Boolean {
        return try {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            powerManager.isPowerSaveMode
        } catch (_: Throwable) {
            false
        }
    }

    private fun isPackageInstalled(packageName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        } catch (_: Throwable) {
            false
        }
    }

    private fun bytesToMb(bytes: Long): Long {
        if (bytes <= 0L) return 0L
        return bytes / (1024L * 1024L)
    }

    private fun safeValue(value: String?): String {
        return value?.takeIf { it.isNotBlank() } ?: "No disponible"
    }

    private companion object {
        const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
        const val BREVENT_PACKAGE = "me.piebridge.brevent"
        const val FREE_FIRE_PACKAGE = "com.dts.freefireth"
        const val FREE_FIRE_MAX_PACKAGE = "com.dts.freefiremax"
    }
}
