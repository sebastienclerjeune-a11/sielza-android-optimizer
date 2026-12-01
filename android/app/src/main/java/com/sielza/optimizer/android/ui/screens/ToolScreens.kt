package com.sielza.optimizer.android.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sielza.optimizer.android.core.detection.AppInventorySnapshot
import com.sielza.optimizer.android.core.detection.DeviceSnapshot
import com.sielza.optimizer.android.core.detection.SystemInfoSnapshot
import com.sielza.optimizer.android.core.detection.label
import com.sielza.optimizer.android.core.metrics.HealthSnapshot
import com.sielza.optimizer.android.domain.AppClass
import com.sielza.optimizer.android.domain.BetaStatus
import com.sielza.optimizer.android.domain.DisplayBoosterReport
import com.sielza.optimizer.android.domain.LightAdvice
import com.sielza.optimizer.android.domain.Risk
import com.sielza.optimizer.android.domain.SafeCommandCatalog
import com.sielza.optimizer.android.ui.components.HudCard
import com.sielza.optimizer.android.ui.components.HudInfoLine
import com.sielza.optimizer.android.ui.components.OutlineHudButton
import com.sielza.optimizer.android.ui.components.SectionHeader
import com.sielza.optimizer.android.ui.components.StatusChip
import com.sielza.optimizer.android.ui.components.StatusState
import com.sielza.optimizer.android.ui.theme.SielzaDanger
import com.sielza.optimizer.android.ui.theme.SielzaMuted
import com.sielza.optimizer.android.ui.theme.SielzaPrimary
import com.sielza.optimizer.android.ui.theme.SielzaSecondary
import com.sielza.optimizer.android.ui.theme.SielzaSuccess
import com.sielza.optimizer.android.ui.theme.SielzaText
import com.sielza.optimizer.android.ui.theme.SielzaWarning

@Composable
private fun Modifier.screen(): Modifier = this
    .fillMaxSize()
    .verticalScroll(rememberScrollState())
    .padding(horizontal = 16.dp, vertical = 12.dp)

private fun betaState(status: BetaStatus): StatusState = when (status) {
    BetaStatus.IMPLEMENTADA_PROBADA -> StatusState.AVAILABLE
    BetaStatus.IMPLEMENTADA_PARCIAL -> StatusState.EXPERIMENTAL
    BetaStatus.EXPERIMENTAL -> StatusState.EXPERIMENTAL
    BetaStatus.BLOQUEADA -> StatusState.BLOCKED
    BetaStatus.PENDIENTE -> StatusState.UNKNOWN
}

private fun riskState(risk: Risk): StatusState = when (risk) {
    Risk.BAJO -> StatusState.AVAILABLE
    Risk.MEDIO -> StatusState.EXPERIMENTAL
    Risk.ALTO -> StatusState.BLOCKED
}

/** Display Booster: solo informa Hz y abre los ajustes oficiales del fabricante. */
@Composable
fun DisplayBoosterScreen(
    snapshot: DeviceSnapshot,
    report: DisplayBoosterReport,
    onRedetect: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(modifier = Modifier.screen(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader("Display Booster", "Frecuencia real del panel · no es FPS del juego")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlineHudButton("Volver a detectar", onRedetect, Modifier.weight(1f))
            OutlineHudButton("Ajustes oficiales", onOpenSettings, Modifier.weight(1f))
        }
        HudCard {
            Text("Frecuencia", style = MaterialTheme.typography.titleSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = SielzaText)
            HudInfoLine("Equipo", "${snapshot.manufacturer} · ${snapshot.model}", SielzaText)
            HudInfoLine("Hz activo", report.activeHzText, SielzaPrimary)
            HudInfoLine("Hz compatibles", report.supportedHzText, SielzaSecondary)
            HudInfoLine("Modo activo", snapshot.display.activeMode?.label() ?: "No disponible", SielzaText)
            report.modeLines.forEach { line -> HudInfoLine("Modo", line, SielzaMuted) }
            Text(report.powerSaveText, style = MaterialTheme.typography.bodySmall, color = SielzaWarning)
            Text(report.manufacturerNote, style = MaterialTheme.typography.labelSmall, color = SielzaMuted)
        }
        HudCard(borderColor = SielzaDanger.copy(alpha = 0.35f)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Cambiar Hz desde Sielza", style = MaterialTheme.typography.titleSmall, color = SielzaText, modifier = Modifier.weight(1f))
                StatusChip("Bloqueado", StatusState.BLOCKED)
            }
            Text(report.warning, style = MaterialTheme.typography.bodySmall, color = SielzaDanger)
            report.guide.forEach { step ->
                Text("• $step", style = MaterialTheme.typography.bodySmall, color = SielzaText)
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}

/** Kernel Lab: exclusivamente lectura. */
@Composable
fun KernelLabScreen(
    snapshot: DeviceSnapshot,
    health: HealthSnapshot,
    systemInfo: SystemInfoSnapshot,
    onRedetect: () -> Unit,
) {
    Column(modifier = Modifier.screen(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader("Kernel Lab", "Información disponible · sin root ni escrituras")
        OutlineHudButton("Volver a detectar", onRedetect, Modifier.fillMaxWidth())
        HudCard {
            Text("Sistema y CPU", style = MaterialTheme.typography.titleSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = SielzaText)
            HudInfoLine("Kernel", systemInfo.kernelVersion, SielzaText)
            HudInfoLine("Arquitectura", systemInfo.primaryAbi, SielzaPrimary)
            HudInfoLine("ABIs soportadas", systemInfo.supportedAbis, SielzaMuted)
            HudInfoLine("Núcleos visibles", systemInfo.cpuCores.takeIf { it > 0 }?.toString() ?: "No disponible", SielzaText)
            HudInfoLine("Gobernador", systemInfo.cpuGovernor, if (systemInfo.governorVisible) SielzaText else SielzaMuted)
            HudInfoLine("Estado térmico", health.thermalLabel, if (health.hasThermalApi) SielzaText else SielzaMuted)
            HudInfoLine("Temp. batería", health.batteryTemperatureC?.let { String.format(java.util.Locale.getDefault(), "%.1f °C", it) } ?: "No disponible", SielzaText)
            HudInfoLine("RAM total / libre", "${snapshot.totalMemoryMb} / ${health.availableMemoryMb} MB", SielzaSecondary)
            HudInfoLine("Almacenamiento libre", "${snapshot.storageFreeMb} MB", SielzaText)
        }
        HudCard(borderColor = SielzaWarning.copy(alpha = 0.3f)) {
            Text("Límites", style = MaterialTheme.typography.titleSmall, color = SielzaWarning)
            Text(systemInfo.note, style = MaterialTheme.typography.bodySmall, color = SielzaText)
            Text(
                "Los gobernadores solo se muestran si el sistema permite leerlos. " +
                    "No se inventan capacidades de rendimiento ni se desactiva la protección térmica.",
                style = MaterialTheme.typography.labelSmall,
                color = SielzaMuted,
            )
        }
        Spacer(Modifier.height(6.dp))
    }
}

/** Bloatware Manager: inventario visible y clasificación; sin desactivación real. */
@Composable
fun AppManagerScreen(
    snapshot: DeviceSnapshot,
    inventory: AppInventorySnapshot,
    onRedetect: () -> Unit,
) {
    val counts = inventory.entries.groupingBy { it.appClass }.eachCount()
    Column(modifier = Modifier.screen(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader("Bloatware Manager", "Inventario visible · clasificación A/B/C/D")
        OutlineHudButton("Volver a detectar", onRedetect, Modifier.fillMaxWidth())
        HudCard {
            Text("Resumen", style = MaterialTheme.typography.titleSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = SielzaText)
            HudInfoLine("Modelo", snapshot.model, SielzaText)
            HudInfoLine("Paquetes visibles", inventory.visibleCount.toString(), SielzaPrimary)
            HudInfoLine("A · opcionales fabricante", (counts[AppClass.A] ?: 0).toString(), SielzaSuccess)
            HudInfoLine("B · usuario", (counts[AppClass.B] ?: 0).toString(), SielzaSecondary)
            HudInfoLine("C · sistema importante", (counts[AppClass.C] ?: 0).toString(), SielzaWarning)
            HudInfoLine("D · críticos", (counts[AppClass.D] ?: 0).toString(), SielzaDanger)
            Text(inventory.visibilityNote, style = MaterialTheme.typography.labelSmall, color = SielzaMuted)
            if (inventory.truncated) {
                Text("Mostrando los primeros ${inventory.entries.size} paquetes por rendimiento.", style = MaterialTheme.typography.labelSmall, color = SielzaWarning)
            }
        }
        HudCard(borderColor = SielzaDanger.copy(alpha = 0.35f)) {
            Text("Desactivación", style = MaterialTheme.typography.titleSmall, color = SielzaDanger)
            Text(
                "Bloqueada: no existen listas verificadas por modelo y firmware. " +
                    "Sielza no usa listas universales, no ejecuta pm clear y no desactiva System UI, " +
                    "instalador, ajustes, telefonía, Google crítico, seguridad, accesibilidad, teclados, " +
                    "entrada, actualizaciones ni launcher sin alternativa probada.",
                style = MaterialTheme.typography.bodySmall,
                color = SielzaText,
            )
            Text(
                "Antes de habilitar cualquier desactivación haría falta: estado original, dependencias, " +
                    "explicación de pérdidas, riesgo, confirmación, ejecutor verificado y restauración comprobada.",
                style = MaterialTheme.typography.labelSmall,
                color = SielzaMuted,
            )
        }
        inventory.entries.forEach { entry ->
            HudCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(entry.label, style = MaterialTheme.typography.titleSmall, color = SielzaText, modifier = Modifier.weight(1f))
                    StatusChip("${entry.appClass.code} · ${entry.appClass.label}", betaClassState(entry.appClass))
                }
                Text(entry.packageName, style = MaterialTheme.typography.labelSmall, color = SielzaMuted)
                HudInfoLine("Fabricante", entry.manufacturerHint, SielzaText)
                HudInfoLine("Versión", entry.versionName ?: "No disponible", SielzaText)
                HudInfoLine("Riesgo", entry.risk.name, riskColor(entry.risk))
                HudInfoLine("Desactivable", if (entry.disableAllowed) "Solo con ejecutor verificado" else "No", if (entry.disableAllowed) SielzaWarning else SielzaDanger)
                Text(entry.reason, style = MaterialTheme.typography.labelSmall, color = SielzaMuted)
                Text("Restauración: ${entry.restoreMethod}", style = MaterialTheme.typography.labelSmall, color = SielzaText)
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}

private fun betaClassState(appClass: AppClass): StatusState = when (appClass) {
    AppClass.A -> StatusState.EXPERIMENTAL
    AppClass.B -> StatusState.UNKNOWN
    AppClass.C -> StatusState.EXPERIMENTAL
    AppClass.D -> StatusState.BLOCKED
}

private fun riskColor(risk: Risk): androidx.compose.ui.graphics.Color = when (risk) {
    Risk.BAJO -> SielzaSuccess
    Risk.MEDIO -> SielzaWarning
    Risk.ALTO -> SielzaDanger
}

/** Launcher ligero: recomendaciones y ajustes del sistema, sin matar procesos. */
@Composable
fun LauncherLightScreen(
    inventory: AppInventorySnapshot,
    advice: List<LightAdvice>,
    onOpenDefaultApps: () -> Unit,
) {
    Column(modifier = Modifier.screen(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader("Launcher y modo ligero", "Tu equipo sigue siendo tuyo")
        HudCard {
            Text("Launcher predeterminado", style = MaterialTheme.typography.titleSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = SielzaText)
            HudInfoLine("Nombre", inventory.launcherLabel, SielzaPrimary)
            HudInfoLine("Paquete", inventory.launcherPackage ?: "No disponible", SielzaMuted)
            OutlineHudButton("Abrir apps predeterminadas", onOpenDefaultApps, Modifier.fillMaxWidth())
        }
        HudCard {
            advice.forEach { item ->
                Text(item.title, style = MaterialTheme.typography.titleSmall, color = SielzaSecondary)
                Text(item.detail, style = MaterialTheme.typography.bodySmall, color = SielzaText)
                Spacer(Modifier.height(4.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}

/** Brevent: información y guía oficial; el MVP no depende de esta app. */
@Composable
fun BreventManagerScreen(snapshot: DeviceSnapshot) {
    Column(modifier = Modifier.screen(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader("Brevent Manager", "Aplicación independiente · integración informativa")
        HudCard {
            Text("Detección", style = MaterialTheme.typography.titleSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = SielzaText)
            HudInfoLine("Brevent", if (snapshot.breventPackageInstalled) "Instalado" else "No detectado", if (snapshot.breventPackageInstalled) SielzaSuccess else SielzaMuted)
            HudInfoLine("Dependencia del MVP", "No requerida", SielzaPrimary)
            Text("Sitio oficial: https://brevent.sh/", style = MaterialTheme.typography.labelSmall, color = SielzaSecondary)
        }
        HudCard {
            Text("Cómo funciona", style = MaterialTheme.typography.titleSmall, color = SielzaPrimary)
            Text(
                "Brevent usa App Standby y Force Stop sobre apps que el usuario elige. " +
                    "Puede afectar notificaciones, sincronización y alarmas. " +
                    "Requiere depuración USB o inalámbrica configurada por el usuario.",
                style = MaterialTheme.typography.bodySmall,
                color = SielzaText,
            )
            Text(
                "Sielza no copia comandos internos, no ejecuta listas de comandos, " +
                    "no cierra llamadas, notificaciones, alarmas, accesibilidad ni servicios esenciales.",
                style = MaterialTheme.typography.labelSmall,
                color = SielzaDanger,
            )
        }
        HudCard(borderColor = SielzaSecondary.copy(alpha = 0.3f)) {
            Text("Catálogo seguro documentado", style = MaterialTheme.typography.titleSmall, color = SielzaSecondary)
            Text("• Detectar si Brevent está instalado (API pública de paquetes).", style = MaterialTheme.typography.bodySmall, color = SielzaText)
            Text("• Explicar consecuencias antes de que el usuario actúe en Brevent.", style = MaterialTheme.typography.bodySmall, color = SielzaText)
            Text("• Mostrar guía oficial y requisitos de depuración sin ejecutarlos.", style = MaterialTheme.typography.bodySmall, color = SielzaText)
            Spacer(Modifier.height(4.dp))
            Text(
                "Integración directa: pendiente. La beta funciona igual sin Brevent.",
                style = MaterialTheme.typography.labelSmall,
                color = SielzaMuted,
            )
        }
        Spacer(Modifier.height(6.dp))
    }
}

/** Shizuku/ADB: catálogo limitado, sin texto libre y sin ejecución en esta beta. */
@Composable
fun ShizukuCatalogScreen(snapshot: DeviceSnapshot) {
    Column(modifier = Modifier.screen(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader("Shizuku / ADB", "Opcional · la app funciona sin Shizuku")
        HudCard {
            Text("Estado", style = MaterialTheme.typography.titleSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = SielzaText)
            HudInfoLine("Paquete Shizuku", if (snapshot.shizukuPackageInstalled) "Instalado" else "No detectado", if (snapshot.shizukuPackageInstalled) SielzaSuccess else SielzaMuted)
            HudInfoLine("Enlace real", "No disponible en esta beta", SielzaDanger)
            HudInfoLine("Texto libre", if (SafeCommandCatalog.freeTextAllowed) "Permitido" else "No permitido", SielzaSuccess)
        }
        SectionHeader("Operaciones permitidas", "Solo lectura y APIs públicas")
        SafeCommandCatalog.allowed.forEach { operation ->
            HudCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(operation.title, style = MaterialTheme.typography.titleSmall, color = SielzaText, modifier = Modifier.weight(1f))
                    StatusChip(operation.status.label, betaState(operation.status))
                }
                Text(operation.purpose, style = MaterialTheme.typography.bodySmall, color = SielzaText)
                HudInfoLine("Compatibilidad", operation.compatibility, SielzaMuted)
                HudInfoLine("Riesgo", operation.risk.name, riskColor(operation.risk))
                HudInfoLine("Permisos", operation.permissions, SielzaText)
                HudInfoLine("Validación", operation.validation, SielzaText)
                HudInfoLine("Antes / después", "${operation.beforeState} / ${operation.afterState}", SielzaMuted)
                HudInfoLine("Restauración", operation.restore, SielzaText)
                Text("Ejecutor: ${operation.executor}", style = MaterialTheme.typography.labelSmall, color = SielzaSecondary)
            }
        }
        SectionHeader("Operaciones bloqueadas", "No disponibles ni ejecutables")
        SafeCommandCatalog.blocked.forEach { operation ->
            HudCard(borderColor = SielzaDanger.copy(alpha = 0.25f)) {
                Text(operation.title, style = MaterialTheme.typography.titleSmall, color = SielzaDanger)
                Text(operation.reason, style = MaterialTheme.typography.bodySmall, color = SielzaText)
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}
