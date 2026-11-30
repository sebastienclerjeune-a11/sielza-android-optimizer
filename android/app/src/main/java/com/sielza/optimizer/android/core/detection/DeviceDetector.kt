package com.sielza.optimizer.android.core.detection

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display

class DeviceDetector(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    fun detect(): DeviceSnapshot {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        @SuppressLint("NewApi")
        activityManager.getMemoryInfo(memoryInfo)

        val refreshRates = readRefreshRates()
        val displayMetrics = context.resources.displayMetrics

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
            refreshRatesHz = refreshRates,
            displayWidthPx = displayMetrics.widthPixels,
            displayHeightPx = displayMetrics.heightPixels,
            displayDensityDpi = displayMetrics.densityDpi,
            shizukuPackageInstalled = isPackageInstalled(SHIZUKU_PACKAGE),
            freeFireInstalled = isPackageInstalled(FREE_FIRE_PACKAGE),
            freeFireMaxInstalled = isPackageInstalled(FREE_FIRE_MAX_PACKAGE),
        )
    }

    private fun readRefreshRates(): List<Float> {
        return try {
            val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
            val displays = displayManager.displays
            if (displays.isEmpty()) return emptyList()

            val rates = mutableSetOf<Float>()
            for (display in displays) {
                for (mode in display.supportedModes) {
                    if (mode.refreshRate > 0f) {
                        rates += mode.refreshRate
                    }
                }
            }
            rates.sorted()
        } catch (_: Throwable) {
            emptyList()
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
        const val FREE_FIRE_PACKAGE = "com.dts.freefireth"
        const val FREE_FIRE_MAX_PACKAGE = "com.dts.freefiremax"
    }
}
