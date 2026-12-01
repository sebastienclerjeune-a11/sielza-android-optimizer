package com.sielza.optimizer.android.core.detection

import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import com.sielza.optimizer.android.domain.AppInventoryEntry
import com.sielza.optimizer.android.domain.BloatwareClassifier
import com.sielza.optimizer.android.domain.VerifiedOptionalLists

/** Inventario visible. En Android 11+ puede estar filtrado por privacidad del sistema. */
data class AppInventorySnapshot(
    val entries: List<AppInventoryEntry>,
    val visibleCount: Int,
    val truncated: Boolean,
    val launcherLabel: String,
    val launcherPackage: String?,
    val breventInstalled: Boolean,
    val visibilityNote: String,
)

class AppInventoryDetector(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    @SuppressLint("NewApi")
    fun detect(
        model: String,
        firmware: String,
        activeInputMethods: Set<String> = emptySet(),
        activeAccessibility: Set<String> = emptySet(),
        maxEntries: Int = 80,
    ): AppInventorySnapshot {
        val verified = VerifiedOptionalLists.forDevice(model, firmware)
        val launcher = readDefaultLauncher()
        val inputMethods = activeInputMethods.ifEmpty {
            readEnabledComponents(Settings.Secure.ENABLED_INPUT_METHODS)
        }
        val accessibility = activeAccessibility.ifEmpty {
            if (secureInt(Settings.Secure.ACCESSIBILITY_ENABLED) == 1) {
                readEnabledComponents(Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            } else {
                emptySet()
            }
        }
        val packages = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getInstalledPackages(PackageManager.PackageInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getInstalledPackages(0)
            }
        } catch (_: Throwable) {
            emptyList()
        }

        val classified = packages.mapNotNull { info ->
            val appInfo = info.applicationInfo ?: return@mapNotNull null
            val name = info.packageName ?: return@mapNotNull null
            val isSystem = appInfo.flags and (
                ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP
                ) != 0
            val entry = BloatwareClassifier.classify(
                packageName = name,
                isSystem = isSystem,
                verifiedOptional = verified,
                activeInputMethods = inputMethods,
                defaultLauncher = launcher.second,
                activeAccessibility = accessibility,
            ).copy(
                label = safeLabel(appInfo),
                versionName = info.versionName?.takeIf { it.isNotBlank() },
            )
            entry
        }.sortedWith(
            compareBy<AppInventoryEntry> { it.appClass.ordinal }
                .thenBy { it.label.lowercase() }
        )

        val truncated = classified.size > maxEntries
        return AppInventorySnapshot(
            entries = if (truncated) classified.take(maxEntries) else classified,
            visibleCount = classified.size,
            truncated = truncated,
            launcherLabel = launcher.first,
            launcherPackage = launcher.second,
            breventInstalled = isPackageInstalled(BREVENT_PACKAGE),
            visibilityNote = "Android 11 y superiores limitan qué paquetes puede ver una app. " +
                "Este inventario es parcial: contrasta siempre con Ajustes > Aplicaciones. " +
                "No se usa QUERY_ALL_PACKAGES.",
        )
    }

    private fun readDefaultLauncher(): Pair<String, String?> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolve = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.resolveActivity(
                    intent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()),
                )
            } else {
                @Suppress("DEPRECATION")
                packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            }
        } catch (_: Throwable) {
            null
        }
        val name = resolve?.activityInfo?.packageName
        val label = resolve?.loadLabel(packageManager)?.toString()?.takeIf { it.isNotBlank() }
        return (label ?: "No disponible") to name
    }

    private fun safeLabel(appInfo: ApplicationInfo): String = try {
        appInfo.loadLabel(packageManager)?.toString()?.takeIf { it.isNotBlank() }
            ?: appInfo.packageName.substringAfterLast('.')
    } catch (_: Throwable) {
        appInfo.packageName.substringAfterLast('.')
    }

    /** Solo lectura de la configuración del propio usuario para proteger teclados/accesibilidad. */
    private fun readEnabledComponents(key: String): Set<String> = try {
        Settings.Secure.getString(context.contentResolver, key)
            ?.split(':')
            ?.mapNotNull { ComponentName.unflattenFromString(it)?.packageName }
            ?.toSet()
            ?: emptySet()
    } catch (_: Throwable) {
        emptySet()
    }

    private fun secureInt(key: String): Int = try {
        Settings.Secure.getInt(context.contentResolver, key, 0)
    } catch (_: Throwable) {
        0
    }

    private fun isPackageInstalled(packageName: String): Boolean = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(packageName, 0)
        }
        true
    } catch (_: Throwable) {
        false
    }

    private companion object {
        const val BREVENT_PACKAGE = "me.piebridge.brevent"
    }
}
