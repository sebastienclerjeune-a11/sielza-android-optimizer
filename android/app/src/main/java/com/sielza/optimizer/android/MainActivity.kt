package com.sielza.optimizer.android

import android.app.NotificationManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.sielza.optimizer.android.domain.CapabilitySet
import com.sielza.optimizer.android.domain.DeviceTierEvaluator
import com.sielza.optimizer.android.domain.GameSettingRecommendation
import com.sielza.optimizer.android.domain.GameSettingsAdvisor
import com.sielza.optimizer.android.domain.GaugeTone
import com.sielza.optimizer.android.domain.HealthComparison
import com.sielza.optimizer.android.domain.HealthGaugeCalculator
import com.sielza.optimizer.android.domain.HealthMetrics
import com.sielza.optimizer.android.domain.MetricDelta
import com.sielza.optimizer.android.domain.PerformanceTier
import com.sielza.optimizer.android.domain.Plan
import com.sielza.optimizer.android.domain.ProfileMode
import com.sielza.optimizer.android.domain.ProfilePlanner
import com.sielza.optimizer.android.domain.ProfileSuggestion
import com.sielza.optimizer.android.domain.TierDecision
import com.sielza.optimizer.android.ui.components.GradientButton
import com.sielza.optimizer.android.ui.components.HeroRing
import com.sielza.optimizer.android.ui.components.HudBackground
import com.sielza.optimizer.android.ui.components.HudBottomBar
import com.sielza.optimizer.android.ui.components.HudCard
import com.sielza.optimizer.android.ui.components.HudInfoLine
import com.sielza.optimizer.android.ui.components.HudTab
import com.sielza.optimizer.android.ui.components.MiniMetric
import com.sielza.optimizer.android.ui.components.OutlineHudButton
import com.sielza.optimizer.android.ui.components.SectionHeader
import com.sielza.optimizer.android.ui.components.StatusChip
import com.sielza.optimizer.android.ui.components.StatusState
import com.sielza.optimizer.android.ui.components.SummaryTile
import com.sielza.optimizer.android.ui.components.fractionToPercent
import com.sielza.optimizer.android.ui.theme.SielzaDanger
import com.sielza.optimizer.android.ui.theme.SielzaMuted
import com.sielza.optimizer.android.ui.theme.SielzaPrimary
import com.sielza.optimizer.android.ui.theme.SielzaSecondary
import com.sielza.optimizer.android.ui.theme.SielzaSuccess
import com.sielza.optimizer.android.ui.theme.SielzaText
import com.sielza.optimizer.android.ui.theme.SielzaWarning
import com.sielza.optimizer.android.ui.theme.SielzaTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )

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
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    SielzaApp(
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
private fun SielzaApp(
    snapshot: DeviceSnapshot,
    profiles: List<PerformanceProfile>,
    rollbackStore: RollbackStore,
    healthMonitor: HealthMonitor,
    notificationPolicyAccess: Boolean,
) {
    var tab by remember { mutableStateOf(HudTab.INICIO) }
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
    val capabilities = remember(capabilityInput) { CapabilityEvaluator.evaluate(capabilityInput) }
    val plan = remember(capabilities) { ProfilePlanner.buildPlan(capabilities) }
    val suggestion = remember(capabilityInput) { CapabilityEvaluator.suggestProfile(capabilityInput) }
    val tierDecision = remember(snapshot) {
        DeviceTierEvaluator.evaluate(snapshot.totalMemoryMb, snapshot.apiLevel)
    }
    val gameRecommendations = remember(tierDecision) {
        GameSettingsAdvisor.forTier(tierDecision.tier)
    }

    val onRefresh: () -> Unit = { health = healthMonitor.snapshot() }
    val onStartMeasure: () -> Unit = {
        val start = healthMonitor.snapshot()
        sessionStart = start
        health = start
        comparison = emptyList()
    }
    val onCloseMeasure: () -> Unit = {
        sessionStart?.let { start ->
            val end = healthMonitor.snapshot()
            comparison = HealthComparison.compare(start.toMetrics(), end.toMetrics())
            health = end
            sessionStart = null
        }
    }
    val onRegisterProfile: (PerformanceProfile) -> Unit = { profile ->
        rollbackStore.save(
            ChangeRecord(
                id = UUID.randomUUID().toString(),
                profileId = profile.id,
                title = profile.title,
                timestamp = nowStamp(),
                appliedActions = profile.changes,
                reversible = profile.reversible,
                status = "REGISTRADO - SIN CAMBIOS REALES AÚN",
            ),
        )
        history = rollbackStore.history()
    }
    val onRestore: () -> Unit = {
        history.lastOrNull()?.let { last ->
            rollbackStore.save(last.copy(status = "PENDIENTE DE RESTAURACIÓN MANUAL"))
            history = rollbackStore.history()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        HudBackground(motionLevel = tierDecision.motionLevel)
        Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
            HudTopBar(snapshot = snapshot, tier = tierDecision.tier)
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (tab) {
                    HudTab.INICIO -> HomeScreen(
                        snapshot = snapshot,
                        health = health,
                        tierDecision = tierDecision,
                        profiles = profiles,
                        history = history,
                        sessionStart = sessionStart,
                        comparison = comparison,
                        onRefresh = onRefresh,
                        onStartMeasure = onStartMeasure,
                        onCloseMeasure = onCloseMeasure,
                        onNavigate = { tab = it },
                    )
                    HudTab.MONITOR -> MonitorScreen(
                        health = health,
                        sessionStart = sessionStart,
                        comparison = comparison,
                        capabilities = capabilities,
                        suggestion = suggestion,
                        plan = plan,
                        onRefresh = onRefresh,
                        onStartMeasure = onStartMeasure,
                        onCloseMeasure = onCloseMeasure,
                    )
                    HudTab.JUEGOS -> GamesScreen(
                        recommendations = gameRecommendations,
                        profiles = profiles,
                        onRegisterProfile = onRegisterProfile,
                    )
                    HudTab.HISTORIAL -> HistoryScreen(
                        history = history,
                        onRestore = onRestore,
                    )
                }
            }
            HudBottomBar(selected = tab, onSelect = { tab = it })
        }
    }
}

@Composable
private fun HudTopBar(snapshot: DeviceSnapshot, tier: PerformanceTier) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .height(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.horizontalGradient(listOf(SielzaPrimary, SielzaSecondary)))
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "SZ",
                color = Color(0xFF041014),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "SIELZA",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SielzaText,
            )
            Text(
                text = "${snapshot.model} · ${tierLabel(tier)}",
                style = MaterialTheme.typography.labelSmall,
                color = SielzaMuted,
            )
        }
        StatusChip(text = "Solo lectura", status = StatusState.UNKNOWN)
    }
}

@Composable
private fun HomeScreen(
    snapshot: DeviceSnapshot,
    health: HealthSnapshot,
    tierDecision: TierDecision,
    profiles: List<PerformanceProfile>,
    history: List<ChangeRecord>,
    sessionStart: HealthSnapshot?,
    comparison: List<MetricDelta>,
    onRefresh: () -> Unit,
    onStartMeasure: () -> Unit,
    onCloseMeasure: () -> Unit,
    onNavigate: (HudTab) -> Unit,
) {
    val ram = HealthGaugeCalculator.ram(health.availableMemoryMb, health.totalMemoryMb)
    val battery = HealthGaugeCalculator.battery(health.batteryPercent, health.batteryCharging)
    val temperature = HealthGaugeCalculator.temperature(health.batteryTemperatureC)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HudCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("DISPOSITIVO", style = MaterialTheme.typography.labelSmall, color = SielzaMuted)
                    Text(
                        text = snapshot.model,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = SielzaText,
                    )
                    Text(
                        text = "${snapshot.brand} · Android ${snapshot.androidRelease} (API ${snapshot.apiLevel})",
                        style = MaterialTheme.typography.bodySmall,
                        color = SielzaMuted,
                    )
                }
                StatusChip(
                    text = tierLabel(tierDecision.tier).uppercase(Locale.getDefault()),
                    status = if (tierDecision.tier == PerformanceTier.LOW) StatusState.EXPERIMENTAL else StatusState.AVAILABLE,
                )
            }
        }

        HudCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("ÚLTIMA LECTURA", style = MaterialTheme.typography.labelMedium, color = SielzaMuted)
                StatusChip(text = "Solo lectura", status = StatusState.UNKNOWN)
            }
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                HeroRing(
                    fraction = ram.fraction,
                    centerValue = fractionToPercent(ram.fraction),
                    centerLabel = "RAM libre",
                    tone = toneColor(ram.tone),
                    motionLevel = tierDecision.motionLevel,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MiniMetric(
                    label = "Batería",
                    value = health.batteryPercent?.let { "$it%" } ?: "N/D",
                    accent = toneColor(battery.tone),
                    modifier = Modifier.weight(1f),
                )
                MiniMetric(
                    label = "Temp.",
                    value = health.batteryTemperatureC?.let { String.format(Locale.getDefault(), "%.1f°", it) } ?: "N/D",
                    accent = toneColor(temperature.tone),
                    modifier = Modifier.weight(1f),
                )
                MiniMetric(
                    label = "Libre",
                    value = String.format(Locale.getDefault(), "%.1f GB", health.availableMemoryMb / 1024.0),
                    accent = SielzaPrimary,
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                text = "Actualizado ${health.timestamp}",
                style = MaterialTheme.typography.labelSmall,
                color = SielzaMuted,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            GradientButton(
                text = if (sessionStart == null) "Iniciar medición" else "Midiendo…",
                onClick = onStartMeasure,
                modifier = Modifier.weight(1.3f),
            )
            OutlineHudButton(
                text = "Actualizar",
                onClick = onRefresh,
                modifier = Modifier.weight(1f),
            )
        }

        sessionStart?.let { start ->
            MeasuringCard(start = start, onClose = onCloseMeasure)
        }

        if (comparison.isNotEmpty()) {
            ComparisonCard(comparison = comparison)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SummaryTile(
                title = "PERFILES",
                value = "${profiles.size}",
                subtitle = if (profiles.isEmpty()) "Sin Free Fire" else "Listos para revisar",
                accent = SielzaPrimary,
                onClick = { onNavigate(HudTab.JUEGOS) },
                modifier = Modifier.weight(1f),
            )
            SummaryTile(
                title = "HISTORIAL",
                value = "${history.size}",
                subtitle = if (history.isEmpty()) "Sin registros" else "Restauración",
                accent = SielzaSecondary,
                onClick = { onNavigate(HudTab.HISTORIAL) },
                modifier = Modifier.weight(1f),
            )
        }

        Text(
            text = "Esta versión no aplica cambios reales al sistema. El monitor solo mide; los perfiles solo registran.",
            style = MaterialTheme.typography.labelSmall,
            color = SielzaMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun MonitorScreen(
    health: HealthSnapshot,
    sessionStart: HealthSnapshot?,
    comparison: List<MetricDelta>,
    capabilities: CapabilitySet,
    suggestion: ProfileSuggestion,
    plan: Plan,
    onRefresh: () -> Unit,
    onStartMeasure: () -> Unit,
    onCloseMeasure: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SectionHeader(
            title = "Monitor de salud",
            subtitle = "Nivel 1 · solo lectura, sin internet",
        )
        HudCard {
            HudInfoLine("Actualizado", health.timestamp, SielzaMuted)
            HudInfoLine(
                "RAM disponible",
                "${health.availableMemoryMb} / ${health.totalMemoryMb} MB",
                SielzaPrimary,
            )
            HudInfoLine(
                "Estado memoria",
                if (health.lowMemory) "Baja memoria" else "Normal",
                if (health.lowMemory) SielzaWarning else SielzaSuccess,
            )
            HudInfoLine(
                "Batería",
                health.batteryPercent?.let { p ->
                    buildString {
                        append("$p%")
                        if (health.batteryCharging) append(" · cargando")
                    }
                } ?: "No disponible",
                SielzaText,
            )
            HudInfoLine(
                "Temperatura",
                health.batteryTemperatureC?.let {
                    String.format(Locale.getDefault(), "%.1f °C", it)
                } ?: "No disponible",
                SielzaText,
            )
            HudInfoLine(
                "Estado térmico",
                health.thermalLabel,
                if (health.thermalStatus != null && health.thermalStatus > 0) SielzaWarning else SielzaSuccess,
            )
            HudInfoLine(
                "Margen térmico",
                health.thermalHeadroom?.let {
                    String.format(Locale.getDefault(), "%.2f", it)
                } ?: "No disponible",
                SielzaMuted,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            GradientButton(
                text = if (sessionStart == null) "Iniciar medición" else "Midiendo…",
                onClick = onStartMeasure,
                modifier = Modifier.weight(1.3f),
            )
            OutlineHudButton(
                text = "Actualizar",
                onClick = onRefresh,
                modifier = Modifier.weight(1f),
            )
        }

        sessionStart?.let { start ->
            MeasuringCard(start = start, onClose = onCloseMeasure)
        }

        if (comparison.isNotEmpty()) {
            ComparisonCard(comparison = comparison)
        }

        SectionHeader(
            title = "Capacidades",
            subtitle = "Según lo que el sistema expone",
        )
        HudCard {
            Text(
                text = "Sugerencia: ${suggestionModeLabel(suggestion.mode)}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = SielzaPrimary,
            )
            Text(
                text = suggestion.reason,
                style = MaterialTheme.typography.labelSmall,
                color = SielzaMuted,
            )
        }
        HudCard {
            capabilities.entries.forEach { (capability, availability) ->
                val available = availability is Availability.Available
                val state = when {
                    available -> StatusState.AVAILABLE
                    capability == Capability.RESOLUCION_PANTALLA || capability == Capability.FPS_JUEGO ->
                        StatusState.EXPERIMENTAL
                    else -> StatusState.UNKNOWN
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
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
                        color = SielzaText,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (availability is Availability.Unavailable) {
                    Text(
                        text = availability.reason,
                        style = MaterialTheme.typography.labelSmall,
                        color = SielzaMuted,
                    )
                }
            }
        }

        SectionHeader(
            title = "Plan de acciones",
            subtitle = "Vista previa · nada se aplica",
        )
        HudCard {
            if (plan.included.isEmpty()) {
                Text(
                    text = "Ninguna acción incluida con las capacidades actuales.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SielzaMuted,
                )
            } else {
                plan.included.forEach { action ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StatusChip(text = "Preparada", status = StatusState.AVAILABLE)
                        Text(
                            text = action.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = SielzaText,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            if (plan.skipped.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Omitidas", style = MaterialTheme.typography.labelMedium, color = SielzaMuted)
                plan.skipped.forEach { skipped ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StatusChip(text = "Omitida", status = StatusState.BLOCKED)
                        Text(
                            text = skipped.action.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = SielzaText,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text(
                        text = skipped.reason,
                        style = MaterialTheme.typography.labelSmall,
                        color = SielzaMuted,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun GamesScreen(
    recommendations: List<GameSettingRecommendation>,
    profiles: List<PerformanceProfile>,
    onRegisterProfile: (PerformanceProfile) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SectionHeader(
            title = "Ajustes dentro del juego",
            subtitle = "Guía manual · no cambia el juego",
        )
        HudCard {
            Text(
                text = "Cámbialos tú dentro de Free Fire. La app no toca el juego ni sus archivos.",
                style = MaterialTheme.typography.bodySmall,
                color = SielzaMuted,
            )
            recommendations.forEach { recommendation ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = recommendation.setting,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SielzaPrimary,
                    )
                    Text(
                        text = "→ ${recommendation.value}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = SielzaText,
                    )
                    Text(
                        text = recommendation.why,
                        style = MaterialTheme.typography.labelSmall,
                        color = SielzaMuted,
                    )
                }
            }
        }

        SectionHeader(
            title = "Perfiles",
            subtitle = "Solo registran intención; no aplican cambios",
        )
        if (profiles.isEmpty()) {
            HudCard {
                Text(
                    text = "No se detectó Free Fire ni Free Fire Max.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SielzaText,
                )
                Text(
                    text = "Los perfiles aparecerán cuando el juego esté instalado.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SielzaMuted,
                )
            }
        } else {
            profiles.forEach { profile ->
                ProfileCardNew(profile = profile, onRegister = { onRegisterProfile(profile) })
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun HistoryScreen(
    history: List<ChangeRecord>,
    onRestore: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SectionHeader(
            title = "Historial y restauración",
            subtitle = "Cada registro se actualiza, no se duplica",
        )
        if (history.isEmpty()) {
            HudCard {
                Text(
                    text = "Sin cambios registrados.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SielzaText,
                )
                Text(
                    text = "Los perfiles que registres aparecerán aquí.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SielzaMuted,
                )
            }
        } else {
            history.forEach { record ->
                HistoryCard(record = record)
            }
            OutlineHudButton(
                text = "Marcar último cambio para restaurar",
                onClick = onRestore,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Text(
            text = "Esta versión no aplica cambios reales al sistema. El monitor solo mide; los perfiles solo registran.",
            style = MaterialTheme.typography.labelSmall,
            color = SielzaMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun MeasuringCard(start: HealthSnapshot, onClose: () -> Unit) {
    HudCard(borderColor = SielzaWarning.copy(alpha = 0.4f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Medición en curso",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = SielzaWarning,
            )
            StatusChip(text = "En curso", status = StatusState.EXPERIMENTAL)
        }
        Text(
            text = "Iniciada ${start.timestamp}",
            style = MaterialTheme.typography.bodySmall,
            color = SielzaMuted,
        )
        GradientButton(text = "Cerrar medición", onClick = onClose, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun ComparisonCard(comparison: List<MetricDelta>) {
    HudCard {
        Text(
            text = "Comparativa antes / después",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = SielzaText,
        )
        comparison.forEach { delta ->
            Text(
                text = formatDelta(delta),
                style = MaterialTheme.typography.bodySmall,
                color = if (delta.notable) SielzaWarning else SielzaText,
            )
        }
        if (!HealthComparison.hasNotableChange(comparison)) {
            Text(
                text = "Sin cambio detectable en las métricas medidas.",
                style = MaterialTheme.typography.labelSmall,
                color = SielzaMuted,
            )
        }
    }
}

@Composable
private fun ProfileCardNew(profile: PerformanceProfile, onRegister: () -> Unit) {
    HudCard(borderColor = SielzaPrimary.copy(alpha = 0.3f)) {
        Text(
            text = profile.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = SielzaText,
        )
        Text(
            text = profile.summary,
            style = MaterialTheme.typography.bodySmall,
            color = SielzaMuted,
        )
        Text(
            text = "Riesgo ${profile.risk} · " +
                (if (profile.requiresShizuku) "Requiere Shizuku" else "Sin Shizuku") + " · " +
                (if (profile.reversible) "Reversible" else "Sin reversión"),
            style = MaterialTheme.typography.labelSmall,
            color = if (profile.requiresShizuku) SielzaWarning else SielzaSuccess,
        )
        Text("Cambios previstos", style = MaterialTheme.typography.labelMedium, color = SielzaMuted)
        profile.changes.forEach { change ->
            Text(
                text = "• $change",
                style = MaterialTheme.typography.bodySmall,
                color = SielzaText,
            )
        }
        Text(
            text = "Solo registra la intención; no aplica cambios.",
            style = MaterialTheme.typography.labelSmall,
            color = SielzaMuted,
        )
        GradientButton(text = "Registrar previsto", onClick = onRegister, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun HistoryCard(record: ChangeRecord) {
    val pending = record.status.contains("PENDIENTE", ignoreCase = true)
    val accent = if (pending) SielzaWarning else SielzaPrimary
    HudCard(borderColor = accent.copy(alpha = 0.3f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = record.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = SielzaText,
                modifier = Modifier.weight(1f),
            )
            StatusChip(
                text = if (pending) "Pendiente" else "Registrado",
                status = if (pending) StatusState.EXPERIMENTAL else StatusState.AVAILABLE,
            )
        }
        Text(
            text = record.timestamp,
            style = MaterialTheme.typography.labelSmall,
            color = SielzaMuted,
        )
        Text(
            text = record.status,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
        )
    }
}

private fun HealthSnapshot.toMetrics(): HealthMetrics = HealthMetrics(
    availableMemoryMb = availableMemoryMb.toDouble(),
    batteryPercent = batteryPercent?.toDouble(),
    batteryTemperatureC = batteryTemperatureC?.toDouble(),
    thermalStatus = thermalStatus?.toDouble(),
)

private fun nowStamp(): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

private fun toneColor(tone: GaugeTone): Color = when (tone) {
    GaugeTone.OK -> SielzaPrimary
    GaugeTone.WARN -> SielzaWarning
    GaugeTone.DANGER -> SielzaDanger
    GaugeTone.NEUTRAL -> SielzaMuted
}

private fun tierLabel(tier: PerformanceTier): String = when (tier) {
    PerformanceTier.LOW -> "gama baja"
    PerformanceTier.MID -> "gama media"
    PerformanceTier.HIGH -> "gama alta"
}

private fun suggestionModeLabel(mode: ProfileMode): String = when (mode) {
    ProfileMode.RENDIMIENTO -> "Rendimiento"
    ProfileMode.EQUILIBRADO -> "Equilibrado"
    ProfileMode.BATERIA -> "Batería"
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
    Capability.RESOLUCION_PANTALLA -> "Resolución de pantalla"
    Capability.FPS_JUEGO -> "FPS del juego"
    Capability.PERFILES_JUEGO -> "Perfiles de juego"
    Capability.SHIZUKU -> "Shizuku"
}
