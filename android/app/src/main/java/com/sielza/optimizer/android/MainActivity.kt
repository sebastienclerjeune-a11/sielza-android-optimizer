package com.sielza.optimizer.android

import android.app.NotificationManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sielza.optimizer.android.core.detection.CapabilityMapper
import com.sielza.optimizer.android.core.detection.DeviceDetector
import com.sielza.optimizer.android.core.detection.DeviceSnapshot
import com.sielza.optimizer.android.core.metrics.HealthMonitor
import com.sielza.optimizer.android.core.metrics.HealthSnapshot
import com.sielza.optimizer.android.core.profiles.PerformanceProfile
import com.sielza.optimizer.android.core.profiles.ProfileCatalog
import com.sielza.optimizer.android.core.rollback.ChangeRecord
import com.sielza.optimizer.android.core.rollback.RollbackStore
import com.sielza.optimizer.android.domain.Availability
import com.sielza.optimizer.android.domain.Capability
import com.sielza.optimizer.android.domain.CapabilityEvaluator
import com.sielza.optimizer.android.domain.DeviceTierEvaluator
import com.sielza.optimizer.android.domain.GameSettingsAdvisor
import com.sielza.optimizer.android.domain.HealthComparison
import com.sielza.optimizer.android.domain.HealthGaugeCalculator
import com.sielza.optimizer.android.domain.HealthMetrics
import com.sielza.optimizer.android.domain.MetricDelta
import com.sielza.optimizer.android.domain.MotionLevel
import com.sielza.optimizer.android.domain.PerformanceTier
import com.sielza.optimizer.android.domain.ProfilePlanner
import com.sielza.optimizer.android.ui.components.MetricGauge
import com.sielza.optimizer.android.ui.components.StatusChip
import com.sielza.optimizer.android.ui.components.StatusState
import com.sielza.optimizer.android.ui.theme.SielzaTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val snapshot = DeviceDetector(this).detect()
        val rollbackStore = RollbackStore(this)
        val healthMonitor = HealthMonitor(this)
        val notificationManager = getSystemService(NotificationManager::class.java)
        val notificationPolicyAccess = notificationManager?.isNotificationPolicyAccessGranted == true
        val profiles = ProfileCatalog.profilesFor(
            deviceHasFreeFire = snapshot.freeFireInstalled,
            deviceHasFreeFireMax = snapshot.freeFireMaxInstalled,
        )

        setContent {
            SielzaTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SielzaHomeScreen(
                        snapshot = snapshot,
                        profiles = profiles,
                        rollbackStore = rollbackStore,
                        healthMonitor = healthMonitor,
                        notificationPolicyAccess = notificationPolicyAccess,
                    )
                }
            }
        }
    }
}

@Composable
private fun SielzaHomeScreen(
    snapshot: DeviceSnapshot,
    profiles: List<PerformanceProfile>,
    rollbackStore: RollbackStore,
    healthMonitor: HealthMonitor,
    notificationPolicyAccess: Boolean,
) {
    val scrollState = rememberScrollState()
    var history by remember { mutableStateOf(rollbackStore.history()) }
    var health by remember { mutableStateOf(healthMonitor.snapshot()) }
    var sessionStart by remember { mutableStateOf<HealthSnapshot?>(null) }
    var comparison by remember { mutableStateOf<List<MetricDelta>>(emptyList()) }

    val capabilityInput = remember(snapshot, health, notificationPolicyAccess) {
        CapabilityMapper.map(
            snapshot = snapshot,
            health = health,
            notificationPolicyAccessGranted = notificationPolicyAccess,
        )
    }
    val capabilities = remember(capabilityInput) {
        CapabilityEvaluator.evaluate(capabilityInput)
    }
    val plan = remember(capabilities) { ProfilePlanner.buildPlan(capabilities) }
    val suggestion = remember(capabilityInput) {
        CapabilityEvaluator.suggestProfile(capabilityInput)
    }
    val tierDecision = remember(snapshot) {
        DeviceTierEvaluator.evaluate(snapshot.totalMemoryMb, snapshot.apiLevel)
    }
    val gameRecommendations = remember(tierDecision) {
        GameSettingsAdvisor.forTier(tierDecision.tier)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        Text(
            text = "Sielza Android Optimizer",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "MVP en construcción",
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Android primero. Optimización real, medible y reversible.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(16.dp))
        HudMetricsPanel(health = health, motionLevel = tierDecision.motionLevel)

        Spacer(modifier = Modifier.height(24.dp))
        SectionTitle("Diagnóstico del dispositivo")
        Spacer(modifier = Modifier.height(8.dp))

        InfoRow("Marca", snapshot.brand)
        InfoRow("Fabricante", snapshot.manufacturer)
        InfoRow("Modelo", snapshot.model)
        InfoRow("Device", snapshot.device)
        InfoRow("Producto", snapshot.product)
        InfoRow("Android", "${snapshot.androidRelease} (API ${snapshot.apiLevel})")
        InfoRow("RAM total detectada", "${snapshot.totalMemoryMb} MB aprox.")
        InfoRow("RAM disponible", "${snapshot.availableMemoryMb} MB aprox.")
        InfoRow("Umbral baja memoria", "${snapshot.memoryThresholdMb} MB aprox.")
        InfoRow("Estado memoria", if (snapshot.lowMemory) "Baja memoria" else "Normal")
        InfoRow(
            "Refresh rates",
            if (snapshot.refreshRatesHz.isEmpty()) {
                "No disponible"
            } else {
                snapshot.refreshRatesHz.joinToString(", ") { "${it} Hz" }
            },
        )
        InfoRow("Resolución", "${snapshot.displayWidthPx} x ${snapshot.displayHeightPx} px")
        InfoRow("Densidad", "${snapshot.displayDensityDpi} dpi")
        InfoRow("Paquete Shizuku", if (snapshot.shizukuPackageInstalled) "Detectado" else "No detectado")
        InfoRow("Free Fire", if (snapshot.freeFireInstalled) "Instalado" else "No detectado")
        InfoRow("Free Fire Max", if (snapshot.freeFireMaxInstalled) "Instalado" else "No detectado")

        Spacer(modifier = Modifier.height(24.dp))
        SectionTitle("Monitor de salud - nivel 1")
        Text(
            text = "Solo lectura. Sin Shizuku, sin internet y sin servicio en segundo plano.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(8.dp))
        InfoRow("Actualizado", health.timestamp)
        InfoRow("RAM disponible", "${health.availableMemoryMb} MB de ${health.totalMemoryMb} MB")
        InfoRow("Estado memoria", if (health.lowMemory) "Baja memoria" else "Normal")
        InfoRow(
            "Batería",
            buildString {
                append(health.batteryPercent?.let { "$it%" } ?: "No disponible")
                if (health.batteryCharging) append(" (cargando)")
            },
        )
        InfoRow(
            "Temperatura batería",
            health.batteryTemperatureC?.let { String.format(Locale.getDefault(), "%.1f °C", it) }
                ?: "No disponible",
        )
        InfoRow("Estado térmico", health.thermalLabel)
        InfoRow(
            "Margen térmico",
            health.thermalHeadroom?.let { String.format(Locale.getDefault(), "%.2f", it) }
                ?: "No disponible",
        )

        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { health = healthMonitor.snapshot() },
                modifier = Modifier.weight(1f),
            ) {
                Text("Actualizar")
            }
            Button(
                onClick = {
                    sessionStart = healthMonitor.snapshot()
                    comparison = emptyList()
                },
                modifier = Modifier.weight(1f),
            ) {
                Text("Iniciar medición")
            }
        }
        sessionStart?.let { start ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Medición en curso desde ${start.timestamp}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = {
                    val end = healthMonitor.snapshot()
                    val before = HealthMetrics(
                        availableMemoryMb = start.availableMemoryMb.toDouble(),
                        batteryPercent = start.batteryPercent?.toDouble(),
                        batteryTemperatureC = start.batteryTemperatureC?.toDouble(),
                        thermalStatus = start.thermalStatus?.toDouble(),
                    )
                    val after = HealthMetrics(
                        availableMemoryMb = end.availableMemoryMb.toDouble(),
                        batteryPercent = end.batteryPercent?.toDouble(),
                        batteryTemperatureC = end.batteryTemperatureC?.toDouble(),
                        thermalStatus = end.thermalStatus?.toDouble(),
                    )
                    comparison = HealthComparison.compare(before, after)
                    health = end
                    sessionStart = null
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Cerrar medición")
            }
        }
        if (comparison.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Comparativa antes/después",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
            )
            comparison.forEach { delta ->
                Text(
                    text = formatDelta(delta),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (!HealthComparison.hasNotableChange(comparison)) {
                Text(
                    text = "Sin cambio detectable en las métricas medidas.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        SectionTitle("Capacidades detectadas")
        Text(
            text = "Sugerencia: ${suggestion.mode}. ${suggestion.reason}",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(8.dp))
        capabilities.entries.forEach { (capability, availability) ->
            val available = availability is Availability.Available
            val state = when {
                available -> StatusState.AVAILABLE
                capability == Capability.RESOLUCION_PANTALLA ||
                    capability == Capability.FPS_JUEGO -> StatusState.EXPERIMENTAL
                else -> StatusState.UNKNOWN
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatusChip(
                    text = when (state) {
                        StatusState.AVAILABLE -> "Soportado"
                        StatusState.EXPERIMENTAL -> "Experimental"
                        StatusState.BLOCKED -> "Bloqueado"
                        StatusState.UNKNOWN -> "No disponible"
                    },
                    status = state,
                )
                Text(
                    text = capabilityLabel(capability),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (availability is Availability.Unavailable) {
                Text(
                    text = "  ${availability.reason}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Plan de acciones (vista previa, nada se aplica)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
        )
        if (plan.isEmpty) {
            StatusChip(text = "Ninguna acción incluida", status = StatusState.UNKNOWN)
        } else {
            plan.included.forEach { action ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatusChip(text = "Preparada", status = StatusState.AVAILABLE)
                    Text(text = action.name, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        if (plan.skipped.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text("Omitidas:", style = MaterialTheme.typography.bodySmall, modifier = Modifier.fillMaxWidth())
            plan.skipped.forEach { skipped ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatusChip(text = "Omitida", status = StatusState.BLOCKED)
                    Text(
                        text = skipped.action.name,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    text = "  ${skipped.reason}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        SectionTitle("Modo de interfaz")
        Text(
            text = "Gama detectada: ${tierLabel(tierDecision.tier)} · Animaciones: ${motionLabel(tierDecision.motionLevel)}",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = tierDecision.reason,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = "La app reduce sus propios efectos en gama baja. No cambia el juego ni el sistema.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(24.dp))
        SectionTitle("Ajustes recomendados dentro del juego")
        StatusChip(text = "Guía manual · No cambia el juego", status = StatusState.UNKNOWN)
        Text(
            text = "Cámbialos tú dentro de Free Fire. La app no toca el juego ni sus archivos.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(8.dp))
        gameRecommendations.forEach { recommendation ->
            Text(
                text = "• ${recommendation.setting}: ${recommendation.value}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = "  ${recommendation.why}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        SectionTitle("Perfiles detectados")
        Spacer(modifier = Modifier.height(8.dp))

        if (profiles.isEmpty()) {
            Text(
                text = "No se detectó Free Fire ni Free Fire Max. Los perfiles aparecerán cuando el juego esté instalado.",
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            profiles.forEach { profile ->
                ProfileCard(
                    profile = profile,
                    onApply = {
                        val record = ChangeRecord(
                            id = UUID.randomUUID().toString(),
                            profileId = profile.id,
                            title = profile.title,
                            timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
                            appliedActions = profile.changes,
                            reversible = profile.reversible,
                            status = "REGISTRADO - SIN CAMBIOS REALES AÚN",
                        )
                        rollbackStore.save(record)
                        history = rollbackStore.history()
                    },
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        SectionTitle("Historial y restauración")
        Spacer(modifier = Modifier.height(8.dp))

        if (history.isEmpty()) {
            Text("Sin cambios registrados.", style = MaterialTheme.typography.bodyMedium)
        } else {
            history.take(5).forEach { record ->
                Text(
                    text = "${record.timestamp} - ${record.title} - ${record.status}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    history.lastOrNull()?.let { last ->
                        rollbackStore.save(
                            last.copy(status = "PENDIENTE DE RESTAURACIÓN MANUAL")
                        )
                        history = rollbackStore.history()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Marcar último cambio para restaurar")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Esta versión no aplica cambios reales al sistema. El monitor solo mide; los perfiles solo registran.",
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun HudMetricsPanel(health: HealthSnapshot, motionLevel: MotionLevel) {
    val ramGauge = HealthGaugeCalculator.ram(health.availableMemoryMb, health.totalMemoryMb)
    val batteryGauge = HealthGaugeCalculator.battery(health.batteryPercent, health.batteryCharging)
    val temperatureGauge = HealthGaugeCalculator.temperature(health.batteryTemperatureC)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "ÚLTIMA LECTURA",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                StatusChip(text = "Solo lectura", status = StatusState.UNKNOWN)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                MetricGauge(
                    fraction = ramGauge.fraction,
                    label = "RAM libre",
                    displayValue = ramGauge.displayValue,
                    tone = ramGauge.tone,
                    motionLevel = motionLevel,
                )
                MetricGauge(
                    fraction = batteryGauge.fraction,
                    label = "Batería",
                    displayValue = batteryGauge.displayValue,
                    tone = batteryGauge.tone,
                    motionLevel = motionLevel,
                )
                MetricGauge(
                    fraction = temperatureGauge.fraction,
                    label = "Temp.",
                    displayValue = temperatureGauge.displayValue,
                    tone = temperatureGauge.tone,
                    motionLevel = motionLevel,
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.fillMaxWidth(),
    )
}

private fun tierLabel(tier: PerformanceTier): String = when (tier) {
    PerformanceTier.LOW -> "gama baja"
    PerformanceTier.MID -> "gama media"
    PerformanceTier.HIGH -> "gama alta"
}

private fun motionLabel(level: MotionLevel): String = when (level) {
    MotionLevel.REDUCED -> "reducidas"
    MotionLevel.NORMAL -> "normales"
    MotionLevel.FULL -> "completas"
}

private fun formatDelta(delta: MetricDelta): String {
    val isThermal = delta.name == "Estado térmico"
    val before = if (isThermal) {
        HealthComparison.thermalLabel(delta.before)
    } else {
        String.format(Locale.getDefault(), "%.1f", delta.before)
    }
    val after = if (isThermal) {
        HealthComparison.thermalLabel(delta.after)
    } else {
        String.format(Locale.getDefault(), "%.1f", delta.after)
    }
    val unit = if (isThermal) "" else " ${delta.unit}"
    val verdict = if (delta.notable) "cambio relevante" else "sin cambio detectable"
    return "${delta.name}: $before → $after$unit ($verdict)"
}

private fun capabilityLabel(capability: Capability): String = when (capability) {
    Capability.MONITOR_SALUD -> "Monitor de salud"
    Capability.DND -> "Modo no disturbar"
    Capability.ANIMACIONES_SISTEMA -> "Animaciones del sistema"
    Capability.REFRESH_RATE -> "Tasa de refresco"
    Capability.RESOLUCION_PANTALLA -> "Resolución de pantalla (experimental)"
    Capability.FPS_JUEGO -> "FPS del juego (experimental)"
    Capability.PERFILES_JUEGO -> "Perfiles de juego"
    Capability.SHIZUKU -> "Shizuku"
}

@Composable
private fun ProfileCard(profile: PerformanceProfile, onApply: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(profile.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(profile.summary, style = MaterialTheme.typography.bodySmall)
        Text("Riesgo: ${profile.risk}", style = MaterialTheme.typography.bodySmall)
        Text("Requiere Shizuku: ${if (profile.requiresShizuku) "sí" else "no"}", style = MaterialTheme.typography.bodySmall)
        Text("Reversión: ${if (profile.reversible) "manual prevista" else "no prevista"}", style = MaterialTheme.typography.bodySmall)
        Text("Cambios previstos:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
        profile.changes.forEach { change ->
            Text("• $change", style = MaterialTheme.typography.bodySmall)
        }
        Text(
            text = "Solo registra la intención; no aplica cambios.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(onClick = onApply, modifier = Modifier.fillMaxWidth()) {
            Text("Registrar previsto")
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.4f),
        )
    }
}
