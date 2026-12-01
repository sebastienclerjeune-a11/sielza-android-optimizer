package com.sielza.optimizer.android.domain

/**
 * Clasificación de apps del inventario visible.
 *
 * Esta lista NO es una lista de paquetes a desactivar: es una barrera de seguridad.
 * Las listas verificadas por modelo/firmware están vacías hasta que exista evidencia.
 */
enum class AppClass(val code: String, val label: String) {
    A("A", "Opcional del fabricante"),
    B("B", "Aplicación del usuario"),
    C("C", "Sistema importante"),
    D("D", "Crítica · nunca modificar"),
}

data class AppInventoryEntry(
    val packageName: String,
    val label: String,
    val versionName: String?,
    val isSystem: Boolean,
    val appClass: AppClass,
    val manufacturerHint: String,
    val risk: Risk,
    val disableAllowed: Boolean,
    val restoreMethod: String,
    val reason: String,
)

object BloatwareClassifier {

    /** Protección mínima. No implica que el resto de paquetes sean desactivables. */
    private val CRITICAL_EXACT = setOf(
        "com.android.systemui",
        "com.google.android.packageinstaller",
        "com.android.packageinstaller",
        "com.android.settings",
        "com.android.phone",
        "com.android.incallui",
        "com.android.dialer",
        "com.google.android.gms",
        "com.google.android.gsf",
        "com.android.vending",
        "com.android.inputmethod.latin",
    )

    private val CRITICAL_PREFIXES = listOf(
        "com.android.systemui.",
        "com.google.android.gms.",
        "com.android.providers.",
        "com.android.settings.",
        "com.android.phone.",
    )

    private val MANUFACTURER_PREFIXES = listOf(
        "com.samsung." to "Samsung",
        "com.sec." to "Samsung",
        "com.miui." to "Xiaomi",
        "com.xiaomi." to "Xiaomi",
        "com.huawei." to "Huawei",
        "com.honor." to "Honor",
        "com.transsion." to "Transsion",
        "com.infinix." to "Infinix",
        "com.motorola." to "Motorola",
        "com.qualcomm." to "Qualcomm",
    )

    fun classify(
        packageName: String,
        isSystem: Boolean,
        verifiedOptional: Set<String> = emptySet(),
        activeInputMethods: Set<String> = emptySet(),
        defaultLauncher: String? = null,
        activeAccessibility: Set<String> = emptySet(),
        shizukuReady: Boolean = false,
        rollbackVerified: Boolean = false,
    ): AppInventoryEntry {
        val manufacturer = MANUFACTURER_PREFIXES.firstOrNull { packageName.startsWith(it.first) }?.second
            ?: "No disponible"

        val criticalReason = when {
            packageName in CRITICAL_EXACT -> "Paquete protegido por la política de seguridad de Sielza."
            CRITICAL_PREFIXES.any { packageName.startsWith(it) } -> "Servicio del sistema protegido."
            packageName in activeInputMethods -> "Teclado/servicio de entrada activo."
            packageName == defaultLauncher -> "Launcher predeterminado; solo se cambia desde Ajustes."
            packageName in activeAccessibility -> "Servicio de accesibilidad activo."
            else -> null
        }

        if (criticalReason != null) {
            return AppInventoryEntry(
                packageName = packageName,
                label = packageName.substringAfterLast('.'),
                versionName = null,
                isSystem = isSystem,
                appClass = AppClass.D,
                manufacturerHint = manufacturer,
                risk = Risk.ALTO,
                disableAllowed = false,
                restoreMethod = "No aplica: Sielza no modifica este paquete.",
                reason = criticalReason,
            )
        }

        if (!isSystem) {
            return AppInventoryEntry(
                packageName = packageName,
                label = packageName.substringAfterLast('.'),
                versionName = null,
                isSystem = false,
                appClass = AppClass.B,
                manufacturerHint = manufacturer,
                risk = Risk.MEDIO,
                disableAllowed = false,
                restoreMethod = "El usuario puede desinstalar/activar desde Ajustes del sistema.",
                reason = "App instalada por el usuario. Sielza no la desactiva.",
            )
        }

        if (packageName in verifiedOptional) {
            val allowed = shizukuReady && rollbackVerified
            return AppInventoryEntry(
                packageName = packageName,
                label = packageName.substringAfterLast('.'),
                versionName = null,
                isSystem = true,
                appClass = AppClass.A,
                manufacturerHint = manufacturer,
                risk = if (allowed) Risk.MEDIO else Risk.ALTO,
                disableAllowed = allowed,
                restoreMethod = if (allowed) {
                    "Guardar estado original y restaurar con el ejecutor verificado."
                } else {
                    "No disponible hasta verificar restauración en este modelo/firmware."
                },
                reason = "Incluida en una lista verificada para este modelo/firmware.",
            )
        }

        return AppInventoryEntry(
            packageName = packageName,
            label = packageName.substringAfterLast('.'),
            versionName = null,
            isSystem = true,
            appClass = AppClass.C,
            manufacturerHint = manufacturer,
            risk = Risk.ALTO,
            disableAllowed = false,
            restoreMethod = "No aplica: Sielza no modifica apps del sistema sin lista verificada.",
            reason = "Sin lista verificada para este modelo/firmware; no se puede garantizar dependencias ni restauración.",
        )
    }
}

/** No hay listas verificadas todavía. Nunca se rellena con un catálogo universal. */
object VerifiedOptionalLists {
    fun forDevice(model: String, firmware: String): Set<String> = emptySet()
}
