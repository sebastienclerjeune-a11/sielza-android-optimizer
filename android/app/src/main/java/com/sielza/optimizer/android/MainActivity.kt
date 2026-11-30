package com.sielza.optimizer.android

import android.app.NotificationManager
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.sielza.optimizer.android.core.detection.CapabilityMapper
import com.sielza.optimizer.android.core.detection.DeviceDetector
import com.sielza.optimizer.android.core.detection.DeviceSnapshot
import com.sielza.optimizer.android.core.metrics.HealthMonitor
import com.sielza.optimizer.android.core.metrics.HealthSnapshot
import com.sielza.optimizer.android.core.profiles.PerformanceProfile
import com.sielza.optimizer.android.core.profiles.ProfileCatalog
import com.sielza.optimizer.android.core.profiles.ProfileMode as CoreProfileMode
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
import com.sielza.optimizer.android.ui.components.ModePill
import com.sielza.optimizer.android.ui.components.OutlineHudButton
import com.sielza.optimizer.android.ui.components.PrimaryCta
import com.sielza.optimizer.android.ui.components.RefreshIcon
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

private const val APP_VERSION = "0.1.0"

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
    var showAbout by remember { mutableStateOf(false) }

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
    val onPrimaryAction: () -> Unit = {
        if (sessionStart == null) onStartMeasure() else onCloseMeasure()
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
            HudTopBar(
                snapshot = snapshot,
                tier = tierDecision.tier,
                onRefresh = onRefresh,
                onAbout = { showAbout = true },
            )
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
                        onPrimaryAction = onPrimaryAction,
                        onRefresh = onRefresh,
                        onNavigate = { tab = it },
                    )
                    HudTab.MONITOR -> MonitorScreen(
                        snapshot = snapshot,
                        health = health,
                        sessionStart = sessionStart,
                        comparison = comparison,
                        capabilities = capabilities,
                        suggestion = suggestion,
                        plan = plan,
                        onPrimaryAction = onPrimaryAction,
                        onRefresh = onRefresh,
                    )
                    HudTab.JUEGOS -> GamesScreen(
                        snapshot = snapshot,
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

    if (showAbout) {
        AboutDialog(onDismiss = { showAbout = false })
    }
}

@Composable
private fun HudTopBar(
    snapshot: DeviceSnapshot,
    tier: PerformanceTier,
    onRefresh: () -> Unit,
    onAbout: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.horizontalGradient(listOf(SielzaPrimary, SielzaSecondary)))
                .clickable(onClick = onAbout),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "SZ",
                color = Color(0xFF041014),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "SIELZA",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = SielzaText,
            )
            Text(
                text = "${snapshot.model} · ${tierLabel(tier)} · Android ${snapshot.androidRelease}",
                style = MaterialTheme.typography.labelSmall,
                color = SielzaMuted,
            )
        }
        RoundIconButton(onClick = onRefresh) {
            RefreshIcon(tint = SielzaPrimary)
        }
    }
}

@Composable
private fun RoundIconButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.04f))
            .border(1.dp, SielzaPrimary.copy(alpha = 0.35f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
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
    onPrimaryAction: () -> Unit,
    onRefresh: () -> Unit,
    onNavigate: (HudTab) -> Unit,
) {
    val ram = HealthGaugeCalculator.ram(health.availableMemoryMb, health.totalMemoryMb)
    val battery = HealthGaugeCalculator.battery(health.batteryPercent, health.batteryCharging)
    val temperature = HealthGaugeCalculator.temperature(health.batteryTemperatureC)
    val storage = HealthGaugeCalculator.storage(snapshot.storageFreeMb, snapshot.storageTotalMb)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        HudCard(borderColor = SielzaPrimary.copy(alpha = 0.22f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("SALUD DEL EQUIPO", style = MaterialTheme.typography.labelMedium, color = SielzaMuted)
                StatusChip(
                    text = tierLabel(tierDecision.tier).uppercase(Locale.getDefault()),
                    status = if (tierDecision.tier == PerformanceTier.LOW) StatusState.EXPERIMENTAL else StatusState.AVAILABLE,
                )
            }
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                HeroRing(
                    fraction = ram.fraction,
                    centerValue = formatGb(health.availableMemoryMb),
                    centerLabel = "RAM libre",
                    centerSubLabel = "${fractionToPercent(ram.fraction)} de ${formatGb(health.totalMemoryMb)}",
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
                    fraction = health.batteryPercent?.let { it / 100f },
                    modifier = Modifier.weight(1f),
                )
                MiniMetric(
                    label = "Temp.",
                    value = health.batteryTemperatureC?.let {
                        String.format(Locale.getDefault(), "%.1f°", it)
                    } ?: "N/D",
                    accent = toneColor(temperature.tone),
                    fraction = temperature.fraction,
                    modifier = Modifier.weight(1f),
                )
                MiniMetric(
                    label = "Almacén",
                    value = storage.displayValue,
                    accent = toneColor(storage.tone),
                    fraction = storage.fraction,
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                text = "Lectura del sistema ${health.timestamp}",
                style = MaterialTheme.typography.labelSmall,
                color = SielzaMuted,
            )
        }

        PrimaryCta(
            text = if (sessionStart == null) "ANALIZAR AHORA" else "CERRAR Y COMPARAR",
            subtitle = if (sessionStart == null) {
                "Toma una lectura real · no cambia nada"
            } else {
                "Compara antes / después con tolerancias"
            },
            onClick = onPrimaryAction,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlineHudButton(
                text = "Actualizar lectura",
                onClick = onRefresh,
                modifier = Modifier.weight(1f),
            )
            OutlineHudButton(
                text = "Ver monitor",
                onClick = { onNavigate(HudTab.MONITOR) },
                modifier = Modifier.weight(1f),
            )
        }

        sessionStart?.let { start ->
            MeasuringCard(start = start)
        }

        if (comparison.isNotEmpty()) {
            ComparisonCard(comparison = comparison)
        }

        GameStrip(snapshot = snapshot, profiles = profiles, onOpen = { onNavigate(HudTab.JUEGOS) })

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SummaryTile(
                title = "PERFILES",
                value = "${profiles.size}",
                subtitle = if (profiles.isEmpty()) "Sin juego detectado" else "Ver modos",
                accent = SielzaPrimary,
                onClick = { onNavigate(HudTab.JUEGOS) },
                modifier = Modifier.weight(1f),
                badge = "VER",
            )
            SummaryTile(
                title = "HISTORIAL",
                value = "${history.size}",
                subtitle = if (history.isEmpty()) "Sin registros" else "Ver registros",
                accent = SielzaSecondary,
                onClick = { onNavigate(HudTab.HISTORIAL) },
                modifier = Modifier.weight(1f),
                badge = "VER",
            )
        }

        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Versión de solo lectura: mide y registra, no aplica cambios al sistema. Sin internet.",
            style = MaterialTheme.typography.labelSmall,
            color = SielzaMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun GameStrip(
    snapshot: DeviceSnapshot,
    profiles: List<PerformanceProfile>,
    onOpen: () -> Unit,
) {
    val games = buildList {
        if (snapshot.freeFireInstalled) add("Free Fire")
        if (snapshot.freeFireMaxInstalled) add("Free Fire Max")
    }
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(SielzaSecondary.copy(alpha = 0.18f), SielzaPrimary.copy(alpha = 0.10f))))
            .border(1.dp, SielzaSecondary.copy(alpha = 0.35f), shape)
            .clickable(onClick = onOpen)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (games.isEmpty()) Color.White.copy(alpha = 0.05f) else SielzaSecondary.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (games.isEmpty()) "—" else "FF",
                color = if (games.isEmpty()) SielzaMuted else SielzaText,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (games.isEmpty()) "Sin juego detectado" else games.joinToString(" · "),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = SielzaText,
            )
            Text(
                text = if (profiles.isEmpty()) {
                    "La guía funciona igual; los perfiles aparecen al instalar el juego"
                } else {
                    "${profiles.size} perfiles listos para revisar"
                },
                style = MaterialTheme.typography.labelSmall,
                color = SielzaMuted,
            )
        }
        StatusChip(
            text = if (games.isEmpty()) "Guía" else "Instalado",
            status = if (games.isEmpty()) StatusState.UNKNOWN else StatusState.AVAILABLE,
        )
    }
}

@Composable
private fun MonitorScreen(
    snapshot: DeviceSnapshot,
    health: HealthSnapshot,
    sessionStart: HealthSnapshot?,
    comparison: List<MetricDelta>,
    capabilities: CapabilitySet,
    suggestion: ProfileSuggestion,
    plan: Plan,
    onPrimaryAction: () -> Unit,
    onRefresh: () -> Unit,
) {
    val ram = HealthGaugeCalculator.ram(health.availableMemoryMb, health.totalMemoryMb)
    val battery = HealthGaugeCalculator.battery(health.batteryPercent, health.batteryCharging)
    val temperature = HealthGaugeCalculator.temperature(health.batteryTemperatureC)
    val storage = HealthGaugeCalculator.storage(snapshot.storageFreeMb, snapshot.storageTotalMb)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionHeader(
            title = "Monitor de salud",
            subtitle = "Solo lectura · sin internet · sin permisos especiales",
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MiniMetric(
                label = "RAM libre",
                value = formatGb(health.availableMemoryMb),
                accent = toneColor(ram.tone),
                fraction = ram.fraction,
                modifier = Modifier.weight(1f),
            )
            MiniMetric(
                label = "Batería",
                value = health.batteryPercent?.let {
                    if (health.batteryCharging) "$it%+" else "$it%"
                } ?: "N/D",
                accent = toneColor(battery.tone),
                fraction = health.batteryPercent?.let { it / 100f },
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MiniMetric(
                label = "Temperatura",
                value = health.batteryTemperatureC?.let {
                    String.format(Locale.getDefault(), "%.1f °C", it)
                } ?: "N/D",
                accent = toneColor(temperature.tone),
                fraction = temperature.fraction,
                modifier = Modifier.weight(1f),
            )
            MiniMetric(
                label = "Almacén libre",
                value = storage.displayValue,
                accent = toneColor(storage.tone),
                fraction = storage.fraction,
                modifier = Modifier.weight(1f),
            )
        }

        HudCard {
            HudInfoLine("Actualizado", health.timestamp, SielzaMuted)
            HudInfoLine(
                "RAM",
                "${health.availableMemoryMb} / ${health.totalMemoryMb} MB",
                SielzaPrimary,
            )
            HudInfoLine(
                "Estado memoria",
                if (health.lowMemory) "Baja memoria" else "Normal",
                if (health.lowMemory) SielzaWarning else SielzaSuccess,
            )
            HudInfoLine("Estado térmico", health.thermalLabel, thermalTone(health.thermalStatus))
            HudInfoLine(
                "Margen térmico",
                health.thermalHeadroom?.let {
                    String.format(Locale.getDefault(), "%.2f", it)
                } ?: "No expuesto por este Android",
                SielzaMuted,
            )
        }

        SectionHeader(title = "Equipo", subtitle = "Detectado al iniciar · solo lectura")
        HudCard {
            HudInfoLine(
                "Refresco activo",
                if (snapshot.refreshRateHz > 0f) {
                    String.format(Locale.getDefault(), "%.0f Hz", snapshot.refreshRateHz)
                } else {
                    "No disponible"
                },
                SielzaText,
            )
            HudInfoLine(
                "Modos soportados",
                if (snapshot.refreshRatesHz.isEmpty()) {
                    "No disponible"
                } else {
                    snapshot.refreshRatesHz.joinToString(" / ") {
                        String.format(Locale.getDefault(), "%.0f", it)
                    } + " Hz"
                },
                SielzaMuted,
            )
            HudInfoLine("Núcleos disponibles", "${snapshot.cpuCores}", SielzaText)
            HudInfoLine("Arquitectura", snapshot.supportedAbi, SielzaMuted)
            HudInfoLine(
                "Pantalla",
                "${snapshot.displayWidthPx} × ${snapshot.displayHeightPx} · ${snapshot.displayDensityDpi} dpi",
                SielzaText,
            )
            HudInfoLine(
                "Ahorro de energía",
                if (snapshot.powerSaveMode) "Activado" else "Desactivado",
                if (snapshot.powerSaveMode) SielzaWarning else SielzaSuccess,
            )
            HudInfoLine("Tiempo encendido", uptimeLabel(SystemClock.elapsedRealtime()), SielzaText)
        }

        PrimaryCta(
            text = if (sessionStart == null) "ANALIZAR AHORA" else "CERRAR Y COMPARAR",
            subtitle = if (sessionStart == null) {
                "Lectura puntual para comparar después"
            } else {
                "Segunda lectura y comparativa honesta"
            },
            onClick = onPrimaryAction,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlineHudButton(
                text = "Actualizar",
                onClick = onRefresh,
                modifier = Modifier.weight(1f),
            )
        }

        sessionStart?.let { start ->
            MeasuringCard(start = start)
        }

        if (comparison.isNotEmpty()) {
            ComparisonCard(comparison = comparison)
        }

        SectionHeader(title = "Capacidades", subtitle = "Según lo que expone este Android")
        HudCard {
            Text(
                text = "Sugerencia: ${modeLabel(suggestion.mode)}",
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
            var firstCapability = true
            capabilities.entries.forEach { (capability, availability) ->
                if (!firstCapability) {
                    HorizontalDivider(thickness = 1.dp, color = Color.White.copy(alpha = 0.06f))
                }
                firstCapability = false
                val available = availability is Availability.Available
                val state = when {
                    available -> StatusState.AVAILABLE
                    capability == Capability.RESOLUCION_PANTALLA || capability == Capability.FPS_JUEGO ->
                        StatusState.EXPERIMENTAL
                    else -> StatusState.UNKNOWN
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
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

        SectionHeader(title = "Plan de acciones", subtitle = "Vista previa · nada se ejecuta")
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
                        StatusChip(text = "En vista previa", status = StatusState.AVAILABLE)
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
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun GamesScreen(
    snapshot: DeviceSnapshot,
    recommendations: List<GameSettingRecommendation>,
    profiles: List<PerformanceProfile>,
    onRegisterProfile: (PerformanceProfile) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionHeader(
            title = "Juego y perfiles",
            subtitle = "Los perfiles registran intención; no aplican cambios",
        )

        if (profiles.isEmpty()) {
            HudCard(borderColor = SielzaSecondary.copy(alpha = 0.3f)) {
                Text(
                    text = "No se detectó Free Fire ni Free Fire Max",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = SielzaText,
                )
                Text(
                    text = "Cuando el juego esté instalado, aquí aparecen los modos Rendimiento, " +
                        "Equilibrado y Batería con sus cambios previstos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SielzaMuted,
                )
                Text(
                    text = "La guía de ajustes manuales de abajo funciona igual.",
                    style = MaterialTheme.typography.labelSmall,
                    color = SielzaPrimary,
                )
            }
        } else {
            profiles.groupBy { it.gamePackage ?: "desconocido" }.forEach { (gamePackage, gameProfiles) ->
                GameProfileBlock(
                    gameName = gameName(gamePackage),
                    profiles = gameProfiles,
                    onRegister = onRegisterProfile,
                )
            }
        }

        SectionHeader(
            title = "Ajustes dentro del juego",
            subtitle = "Guía manual · cambia tú, la app no toca el juego",
        )
        HudCard {
            Text(
                text = "Abre Free Fire y ajusta esto a mano. Sin DLLs, sin texturas, sin APK modificada.",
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

        Text(
            text = "Detectado en este equipo: " + buildString {
                append(if (snapshot.freeFireInstalled) "Free Fire" else "sin Free Fire")
                append(" · ")
                append(if (snapshot.freeFireMaxInstalled) "Free Fire Max" else "sin Free Fire Max")
            },
            style = MaterialTheme.typography.labelSmall,
            color = SielzaMuted,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun GameProfileBlock(
    gameName: String,
    profiles: List<PerformanceProfile>,
    onRegister: (PerformanceProfile) -> Unit,
) {
    var selectedMode by remember(profiles) { mutableStateOf(profiles.first().mode) }
    val selected = profiles.firstOrNull { it.mode == selectedMode } ?: profiles.first()
    val accent = modeColor(selected.mode)

    HudCard(borderColor = accent.copy(alpha = 0.35f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(SielzaPrimary.copy(alpha = 0.35f), SielzaSecondary.copy(alpha = 0.35f)))),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (gameName.contains("Max")) "FFM" else "FF",
                    color = SielzaText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = gameName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SielzaText,
                )
                Text(
                    text = "${profiles.size} modos disponibles",
                    style = MaterialTheme.typography.labelSmall,
                    color = SielzaMuted,
                )
            }
            StatusChip(text = "Instalado", status = StatusState.AVAILABLE)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            profiles.forEach { profile ->
                ModePill(
                    text = modeLabel(profile.mode),
                    selected = profile.mode == selectedMode,
                    onClick = { selectedMode = profile.mode },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Text(
            text = selected.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = accent,
        )
        Text(
            text = selected.summary,
            style = MaterialTheme.typography.bodySmall,
            color = SielzaMuted,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            StatusChip(
                text = "Riesgo ${selected.risk.lowercase(Locale.getDefault())}",
                status = riskState(selected.risk),
            )
            StatusChip(
                text = if (selected.requiresShizuku) "Shizuku" else "Sin Shizuku",
                status = if (selected.requiresShizuku) StatusState.EXPERIMENTAL else StatusState.AVAILABLE,
            )
            StatusChip(
                text = if (selected.reversible) "Reversible" else "Sin reversión",
                status = if (selected.reversible) StatusState.AVAILABLE else StatusState.BLOCKED,
            )
        }
        Text("Cambios previstos", style = MaterialTheme.typography.labelMedium, color = SielzaMuted)
        selected.changes.forEach { change ->
            Text(
                text = "• $change",
                style = MaterialTheme.typography.bodySmall,
                color = SielzaText,
            )
        }
        Text(
            text = "Solo registra la intención. Esta versión no aplica el modo.",
            style = MaterialTheme.typography.labelSmall,
            color = SielzaMuted,
        )
        GradientButton(
            text = "Registrar plan ${modeLabel(selected.mode)}",
            onClick = { onRegister(selected) },
            modifier = Modifier.fillMaxWidth(),
        )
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
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionHeader(
            title = "Perfiles registrados",
            subtitle = "Aún no hay cambios reales que revertir",
        )
        if (history.isEmpty()) {
            HudCard {
                Text(
                    text = "Sin registros.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SielzaText,
                )
                Text(
                    text = "Los planes que registres en Juegos aparecen aquí, uno por perfil.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SielzaMuted,
                )
            }
        } else {
            history.forEach { record ->
                HistoryCard(record = record)
            }
            OutlineHudButton(
                text = "Marcar para restaurar (sin efecto real aún)",
                onClick = onRestore,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = "La restauración real se habilitará cuando existan cambios aplicados y " +
                    "verificación de reversión.",
                style = MaterialTheme.typography.labelSmall,
                color = SielzaMuted,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun MeasuringCard(start: HealthSnapshot) {
    HudCard(borderColor = SielzaWarning.copy(alpha = 0.4f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Lectura inicial tomada",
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
        Text(
            text = "Cuando cierres, se toma una segunda lectura y se comparan las dos.",
            style = MaterialTheme.typography.labelSmall,
            color = SielzaMuted,
        )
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

@Composable
private fun AboutDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        HudCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = SielzaPrimary.copy(alpha = 0.4f),
        ) {
            Text(
                text = "ACERCA DE SIELZA",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = SielzaText,
            )
            Text(
                text = "Versión $APP_VERSION · solo lectura · sin internet · sin cuenta",
                style = MaterialTheme.typography.labelSmall,
                color = SielzaMuted,
            )
            HorizontalDivider(thickness = 1.dp, color = Color.White.copy(alpha = 0.08f))
            Text(
                text = "Construida y revisada por varias IAs. Cada revisión queda en docs/revisiones/.",
                style = MaterialTheme.typography.bodySmall,
                color = SielzaMuted,
            )
            AiCredit("Claude", "Revisión inicial de arquitectura y gates (Tanda 1)")
            AiCredit("Antigravity · Gemini", "Revisión de UI, HUD y métricas (Tandas 12 y 17)")
            AiCredit("Codex", "Revisión de jerarquía visual y métricas (Tanda 17)")
            AiCredit("GitHub Copilot", "Revisión de código y estados de la UI (Tandas 13 y 17)")
            AiCredit("OpenCode", "Implementación, pruebas en dispositivo real e integración (Tandas 14-17)")
            HorizontalDivider(thickness = 1.dp, color = Color.White.copy(alpha = 0.08f))
            Text(
                text = "Ninguna IA aplica cambios al sistema sin verificación previa del usuario.",
                style = MaterialTheme.typography.labelSmall,
                color = SielzaMuted,
            )
            GradientButton(
                text = "Cerrar",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun AiCredit(name: String, role: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = SielzaPrimary,
        )
        Text(
            text = role,
            style = MaterialTheme.typography.labelSmall,
            color = SielzaMuted,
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

private fun formatGb(mb: Long): String =
    String.format(Locale.getDefault(), "%.1f GB", mb / 1024.0)

private fun uptimeLabel(millis: Long): String {
    val totalMinutes = (millis / 60_000L).coerceAtLeast(0L)
    val days = totalMinutes / (60 * 24)
    val hours = (totalMinutes % (60 * 24)) / 60
    val minutes = totalMinutes % 60
    return when {
        days > 0 -> "${days}d ${hours}h"
        hours > 0 -> "${hours}h ${minutes}m"
        else -> "${minutes}m"
    }
}

private fun toneColor(tone: GaugeTone): Color = when (tone) {
    GaugeTone.OK -> SielzaPrimary
    GaugeTone.WARN -> SielzaWarning
    GaugeTone.DANGER -> SielzaDanger
    GaugeTone.NEUTRAL -> SielzaMuted
}

private fun thermalTone(status: Int?): Color = when {
    status == null -> SielzaMuted
    status <= 1 -> SielzaSuccess
    status <= 2 -> SielzaWarning
    else -> SielzaDanger
}

private fun tierLabel(tier: PerformanceTier): String = when (tier) {
    PerformanceTier.LOW -> "gama baja"
    PerformanceTier.MID -> "gama media"
    PerformanceTier.HIGH -> "gama alta"
}

private fun modeLabel(mode: ProfileMode): String = when (mode) {
    ProfileMode.RENDIMIENTO -> "Rendimiento"
    ProfileMode.EQUILIBRADO -> "Equilibrado"
    ProfileMode.BATERIA -> "Batería"
}

private fun modeLabel(mode: CoreProfileMode): String = when (mode) {
    CoreProfileMode.RENDIMIENTO -> "Rendimiento"
    CoreProfileMode.EQUILIBRADO -> "Equilibrado"
    CoreProfileMode.BATERIA -> "Batería"
}

private fun modeColor(mode: CoreProfileMode): Color = when (mode) {
    CoreProfileMode.RENDIMIENTO -> SielzaPrimary
    CoreProfileMode.EQUILIBRADO -> SielzaSuccess
    CoreProfileMode.BATERIA -> SielzaSecondary
}

private fun riskState(risk: String): StatusState = when {
    risk.contains("ALTO", ignoreCase = true) -> StatusState.BLOCKED
    risk.contains("MEDIO", ignoreCase = true) -> StatusState.EXPERIMENTAL
    else -> StatusState.AVAILABLE
}

private fun gameName(gamePackage: String): String = when (gamePackage) {
    ProfileCatalog.FREE_FIRE -> "Free Fire"
    ProfileCatalog.FREE_FIRE_MAX -> "Free Fire Max"
    else -> gamePackage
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
