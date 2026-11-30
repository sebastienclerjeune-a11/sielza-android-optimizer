package com.sielza.optimizer.android.core.metrics

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Monitor de salud nivel 1 (docs/MEDICION.md).
 * Solo lectura: sin Shizuku, sin INTERNET, sin servicio en segundo plano.
 */
class HealthMonitor(context: Context) {

    private val appContext = context.applicationContext
    private val activityManager =
        appContext.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    private val powerManager =
        appContext.getSystemService(Context.POWER_SERVICE) as PowerManager
    private val batteryManager =
        appContext.getSystemService(Context.BATTERY_SERVICE) as BatteryManager

    fun snapshot(): HealthSnapshot {
        val memory = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memory)

        val battery = appContext.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
        )

        val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPercent = if (level >= 0 && scale > 0) (level * 100) / scale else null

        val rawTemperature = battery?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, INVALID) ?: INVALID
        val temperature = if (rawTemperature != INVALID) rawTemperature / 10f else null

        val plugged = battery?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val charging = plugged != 0 || batteryManager.isCharging

        val hasThermalApi = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
        val thermalStatus = if (hasThermalApi) powerManager.currentThermalStatus else null

        val hasHeadroomApi = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
        val rawHeadroom = if (hasHeadroomApi) powerManager.getThermalHeadroom(0) else Float.NaN
        val headroom = if (!rawHeadroom.isNaN()) rawHeadroom else null

        return HealthSnapshot(
            timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
            totalMemoryMb = memory.totalMem / BYTES_PER_MB,
            availableMemoryMb = memory.availMem / BYTES_PER_MB,
            lowMemory = memory.lowMemory,
            batteryPercent = batteryPercent,
            batteryCharging = charging,
            batteryTemperatureC = temperature,
            thermalStatus = thermalStatus,
            thermalHeadroom = headroom,
            hasThermalApi = hasThermalApi,
            hasBatteryApi = battery != null,
        )
    }

    private companion object {
        const val BYTES_PER_MB = 1024L * 1024L
        const val INVALID = Int.MIN_VALUE
    }
}
