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
    val shizukuPackageInstalled: Boolean,
    /** Detección de Brevent para la sección informativa; no implica integración ni permisos. */
    val breventPackageInstalled: Boolean = false,
    val freeFireInstalled: Boolean,
    val freeFireMaxInstalled: Boolean,
    /** Hechos de pantalla separados por tipo. Ninguno se rellena con valores ajenos. */
    val display: DeviceDisplayFacts = DeviceDisplayFacts(),
    /** Almacenamiento interno libre y total, leído con StatFs al iniciar. Solo lectura. */
    val storageFreeMb: Long = 0L,
    val storageTotalMb: Long = 0L,
    /** Núcleos que el proceso puede usar según Runtime. No es el total físico garantizado. */
    val cpuCores: Int = 0,
    /** Tasa de refresco activa al iniciar, no los modos soportados. */
    val refreshRateHz: Float = 0f,
    /** Modo ahorro de energía del sistema al iniciar. */
    val powerSaveMode: Boolean = false,
    val supportedAbi: String = "No disponible",
)
