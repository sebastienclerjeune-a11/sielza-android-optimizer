package com.sielza.optimizer.android.core.detection

data class DeviceSnapshot(
    val manufacturer: String,
    val brand: String,
    val model: String,
    val device: String,
    val product: String,
    val androidRelease: String,
    val apiLevel: Int,
    val totalMemoryMb: Long,
    val availableMemoryMb: Long,
    val memoryThresholdMb: Long,
    val lowMemory: Boolean,
    val refreshRatesHz: List<Float>,
    val displayWidthPx: Int,
    val displayHeightPx: Int,
    val displayDensityDpi: Int,
    val shizukuPackageInstalled: Boolean,
    val freeFireInstalled: Boolean,
    val freeFireMaxInstalled: Boolean,
)
