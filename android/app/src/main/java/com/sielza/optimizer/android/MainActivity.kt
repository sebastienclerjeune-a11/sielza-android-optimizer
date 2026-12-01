package com.sielza.optimizer.android

import android.app.NotificationManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import com.sielza.optimizer.android.core.detection.AppInventoryDetector
import com.sielza.optimizer.android.core.detection.AppInventorySnapshot
import com.sielza.optimizer.android.core.detection.CapabilityMapper
import com.sielza.optimizer.android.core.detection.DeviceDetector
import com.sielza.optimizer.android.core.detection.DeviceSnapshot
import com.sielza.optimizer.android.core.detection.DisplayFactsMapper
import com.sielza.optimizer.android.core.detection.DisplayModeInfo
import com.sielza.optimizer.android.core.detection.SystemInfoDetector
import com.sielza.optimizer.android.core.detection.SystemInfoSnapshot
import com.sielza.optimizer.android.core.detection.dpiLabel
import com.sielza.optimizer.android.core.detection.hzLabel
import com.sielza.optimizer.android.core.detection.label
import com.sielza.optimizer.android.core.metrics.HealthMonitor
import com.sielza.optimizer.android.core.metrics.HealthSnapshot
import com.sielza.optimizer.android.core.profiles.PerformanceProfile
import com.sielza.optimizer.android.core.profiles.ProfileCatalog
import com.sielza.optimizer.android.core.profiles.ProfileMode as CoreProfileMode
import com.sielza.optimizer.android.core.rollback.ChangeRecord
import com.sielza.optimizer.android.core.resolution.ResolutionTransactionStore
import com.sielza.optimizer.android.core.rollback.RollbackStore
import com.sielza.optimizer.android.domain.Availability
import com.sielza.optimizer.android.domain.BetaCatalog
import com.sielza.optimizer.android.domain.BetaStatus
import com.sielza.optimizer.android.domain.Capability
import com.sielza.optimizer.android.domain.CapabilityEvaluator
import com.sielza.optimizer.android.domain.CapabilitySet
import com.sielza.optimizer.android.domain.DeviceTierEvaluator
import com.sielza.optimizer.android.domain.DisplayBoosterAdvisor
import com.sielza.optimizer.android.domain.DisplayModeValue
import com.sielza.optimizer.android.domain.FreeFirePrepAdvisor
import com.sielza.optimizer.android.domain.GameSettingRecommendation
import com.sielza.optimizer.android.domain.GameSettingsAdvisor
import com.sielza.optimizer.android.domain.GaugeTone
import com.sielza.optimizer.android.domain.HealthComparison
import com.sielza.optimizer.android.domain.HealthGaugeCalculator
import com.sielza.optimizer.android.domain.HealthMetrics
import com.sielza.optimizer.android.domain.LauncherAdvisor
import com.sielza.optimizer.android.domain.MetricDelta
import com.sielza.optimizer.android.domain.PerformanceTier
import com.sielza.optimizer.android.domain.Plan
import com.sielza.optimizer.android.domain.PrepStep
import com.sielza.optimizer.android.domain.ProfileMode
import com.sielza.optimizer.android.domain.ProfilePlanner
import com.sielza.optimizer.android.domain.ProfileSuggestion
import com.sielza.optimizer.android.domain.TierDecision
import com.sielza.optimizer.android.domain.resolution.ResolutionCalculator
import com.sielza.optimizer.android.domain.resolution.ResolutionCompatibility
import com.sielza.optimizer.android.domain.resolution.ResolutionMode
import com.sielza.optimizer.android.domain.resolution.ResolutionRisk
import com.sielza.optimizer.android.domain.resolution.ResolutionTransaction
import com.sielza.optimizer.android.domain.resolution.ResolutionTransactionLogic
import com.sielza.optimizer.android.domain.resolution.ResolutionTransactionStatus
import com.sielza.optimizer.android.domain.resolution.formatAspectRatio
import com.sielza.optimizer.android.ui.components.GradientButton
import com.sielza.optimizer.android.ui.components.HeroRing
import com.sielza.optimizer.android.ui.components.HudBackground
import com.sielza.optimizer.android.ui.components.HudBottomBar
import com.sielza.optimizer.android.ui.components.HudCard
import com.sielza.optimizer.android.ui.components.LabSection
import com.sielza.optimizer.android.ui.components.LabSectionSelector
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
import com.sielza.optimizer.android.ui.screens.AppManagerScreen
import com.sielza.optimizer.android.ui.screens.BreventManagerScreen
import com.sielza.optimizer.android.ui.screens.DisplayBoosterScreen
import com.sielza.optimizer.android.ui.screens.KernelLabScreen
import com.sielza.optimizer.android.ui.screens.LauncherLightScreen
import com.sielza.optimizer.android.ui.screens.ShizukuCatalogScreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private const val APP_VERSION = "0.1.0"
private const val PREP_PROFILE_ID = "FF_PREP"

class MainActivity : ComponentActivity() {

    /** La Compose registra esta callback para repetir la detección cada vez que la app vuelve a primer plano. */
    private var onResumeDetection: (() -> Unit)? = null

    override fun onResume() {
        super.onResume()
        onResumeDetection?.invoke()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )

        val detector = DeviceDetector(this)
        val initialSnapshot = detector.detect()
        val appDetector = AppInventoryDetector(this)
        val systemInfoDetector = SystemInfoDetector()
        val initialInventory = appDetector.detect(initialSnapshot.model, Build.FINGERPRINT)
        val initialSystemInfo = systemInfoDetector.detect(
            primaryAbi = initialSnapshot.supportedAbi,
            supportedAbis = Build.SUPPORTED_ABIS.joinToString(" / "),
            cpuCores = initialSnapshot.cpuCores,
        )
        val rollbackStore = RollbackStore(this)
        val resolutionTxStore = ResolutionTransactionStore(this)
        val healthMonitor = HealthMonitor(this)
        val notificationManager = getSystemService(NotificationManager::class.java)
        val notificationPolicyAccess = notificationManager?.isNotificationPolicyAccessGranted == true

        val openDisplaySettings: () -> Unit = { openSystemSettings(Settings.ACTION_DISPLAY_SETTINGS) }
        val openDefaultApps: () -> Unit = { openSystemSettings(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS) }
        val openNotificationPolicy: () -> Unit = {
            openSystemSettings(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
        }

        setContent {
            SielzaTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    SielzaApp(
                        initialSnapshot = initialSnapshot,
                        detector = detector,
                        appDetector = appDetector,
                        systemInfoDetector = systemInfoDetector,
                        initialInventory = initialInventory,
                        initialSystemInfo = initialSystemInfo,
                        registerResumeDetection = { callback -> onResumeDetection = callback },
                        rollbackStore = rollbackStore,
                        resolutionTxStore = resolutionTxStore,
                        healthMonitor = healthMonitor,
                        notificationPolicyAccess = notificationPolicyAccess,
                        onOpenDisplaySettings = openDisplaySettings,
                        onOpenDefaultApps = openDefaultApps,
                        onOpenNotificationPolicy = openNotificationPolicy,
                    )
                }
            }
        }
    }

    /** Abre exclusivamente ajustes del sistema; nunca ejecuta comandos de shell. */
    private fun openSystemSettings(action: String) {
        try {
            startActivity(Intent(action))
        } catch (_: Throwable) {
            // El fabricante puede no exponer esta pantalla: la guía textual sigue disponible.
        }
    }
}

@Composable
private fun SielzaApp(
    initialSnapshot: DeviceSnapshot,
    detector: DeviceDetector,
    appDetector: AppInventoryDetector,
    systemInfoDetector: SystemInfoDetector,
    initialInventory: AppInventorySnapshot,
    initialSystemInfo: SystemInfoSnapshot,
    registerResumeDetection: ((() -> Unit)?) -> Unit,
    rollbackStore: RollbackStore,
    resolutionTxStore: ResolutionTransactionStore,
    healthMonitor: HealthMonitor,
    notificationPolicyAccess: Boolean,
    onOpenDisplaySettings: () -> Unit,
    onOpenDefaultApps: () -> Unit,
    onOpenNotificationPolicy: () -> Unit,
) {
    var tab by remember { mutableStateOf(HudTab.INICIO) }
    var labSection by remember { mutableStateOf(LabSection.RESOLUCION) }
    var snapshot by remember { mutableStateOf(initialSnapshot) }
    var inventory by remember { mutableStateOf(initialInventory) }
    var systemInfo by remember { mutableStateOf(initialSystemInfo) }
    var detectedAt by remember { mutableStateOf(System.currentTimeMillis()) }
    var history by remember { mutableStateOf(rollbackStore.history()) }
    var health by remember { mutableStateOf(healthMonitor.snapshot()) }
    var sessionStart by remember { mutableStateOf<HealthSnapshot?>(null) }
    var comparison by remember { mutableStateOf<List<MetricDelta>>(emptyList()) }
    var showAbout by remember { mutableStateOf(false) }
    var resolutionTx by remember { mutableStateOf(resolutionTxStore.load()) }

    val redetect: () -> Unit = {
        val fresh = detector.detect()
        snapshot = fresh
        health = healthMonitor.snapshot()
        inventory = appDetector.detect(fresh.model, Build.FINGERPRINT)
        systemInfo = systemInfoDetector.detect(
            primaryAbi = fresh.supportedAbi,
            supportedAbis = Build.SUPPORTED_ABIS.joinToString(" / "),
            cpuCores = fresh.cpuCores,
        )
        detectedAt = System.currentTimeMillis()
    }

    DisposableEffect(registerResumeDetection) {
        registerResumeDetection(redetect)
        onDispose { registerResumeDetection(null) }
    }

    LaunchedEffect(Unit) {
        val loaded = resolutionTxStore.load()
        val evaluated = ResolutionTransactionLogic.evaluateOnResume(loaded, System.currentTimeMillis())
        if (evaluated != null && evaluated != loaded) {
            resolutionTxStore.save(evaluated)
        }
        resolutionTx = evaluated
    }

    val profiles = remember(snapshot.freeFireInstalled, snapshot.freeFireMaxInstalled) {
        ProfileCatalog.profilesFor(
            deviceHasFreeFire = snapshot.freeFireInstalled,
            deviceHasFreeFireMax = snapshot.freeFireMaxInstalled,
        )
    }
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
    val displayReport = remember(snapshot.display, snapshot.powerSaveMode) {
        DisplayBoosterAdvisor.build(
            activeHz = snapshot.display.activeRefreshRateHz,
            modes = snapshot.display.supportedModes.map { mode ->
                DisplayModeValue(
                    widthPx = mode.widthPx ?: 0,
                    heightPx = mode.heightPx ?: 0,
                    hz = mode.refreshRateHz,
                )
            },
            powerSave = snapshot.powerSaveMode,
        )
    }
    val launcherAdvice = remember(inventory, snapshot) {
        LauncherAdvisor.build(
            launcherLabel = inventory.launcherLabel,
            totalMemoryMb = snapshot.totalMemoryMb,
            availableMemoryMb = snapshot.availableMemoryMb,
        )
    }
    val prepSteps: List<PrepStep> = remember(snapshot, health, notificationPolicyAccess) {
        FreeFirePrepAdvisor.build(
            gameDetected = snapshot.freeFireInstalled || snapshot.freeFireMaxInstalled,
            thermalLabel = health.thermalLabel,
            availableMemoryMb = health.availableMemoryMb,
            totalMemoryMb = health.totalMemoryMb,
            powerSave = health.batteryPercent != null && snapshot.powerSaveMode,
            notificationPolicyAccess = notificationPolicyAccess,
            activeHzKnown = snapshot.display.activeRefreshRateHz != null,
        )
    }
    val prepRecords = history.count { it.profileId == PREP_PROFILE_ID }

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
    val onLogPrep: () -> Unit = {
        rollbackStore.save(
            ChangeRecord(
                id = UUID.randomUUID().toString(),
                profileId = PREP_PROFILE_ID,
                title = "Preparación previa revisada (sin cambios reales)",
                timestamp = nowStamp(),
                appliedActions = prepSteps.map { "${it.id}: ${it.title}" },
                reversible = true,
                status = "REGISTRO LOCAL - SIN CAMBIOS REALES",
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
                        prepSteps = prepSteps,
                        prepRecords = prepRecords,
                        onRegisterProfile = onRegisterProfile,
                        onLogPrep = onLogPrep,
                        onOpenNotificationPolicy = onOpenNotificationPolicy,
                    )
                    HudTab.LAB -> Column(modifier = Modifier.fillMaxSize()) {
                        LabSectionSelector(selected = labSection, onSelect = { labSection = it })
                        when (labSection) {
                            LabSection.RESOLUCION -> ResolutionLabScreen(
                                snapshot = snapshot,
                                detectedAt = detectedAt,
                                tx = resolutionTx,
                                onTxChange = { updated ->
                                    if (updated == null) resolutionTxStore.clear() else resolutionTxStore.save(updated)
                                    resolutionTx = updated
                                },
                                onRedetect = redetect,
                            )
                            LabSection.DISPLAY -> DisplayBoosterScreen(
                                snapshot = snapshot,
                                report = displayReport,
                                onRedetect = redetect,
                                onOpenSettings = onOpenDisplaySettings,
                            )
                            LabSection.KERNEL -> KernelLabScreen(
                                snapshot = snapshot,
                                health = health,
                                systemInfo = systemInfo,
                                onRedetect = redetect,
                            )
                            LabSection.APPS -> AppManagerScreen(
                                snapshot = snapshot,
                                inventory = inventory,
                                onRedetect = redetect,
                            )
                            LabSection.LIGERO -> LauncherLightScreen(
                                inventory = inventory,
                                advice = launcherAdvice,
                                onOpenDefaultApps = onOpenDefaultApps,
                            )
                            LabSection.BREVENT -> BreventManagerScreen(snapshot = snapshot)
                            LabSection.SHIZUKU -> ShizukuCatalogScreen(snapshot = snapshot)
                        }
                    }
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

        SectionHeader(title = "Equipo", subtitle = "Detectado en este dispositivo · solo lectura")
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
            HudInfoLine("Modo activo", (snapshot.display.activeMode?.label() ?: "No disponible"), SielzaText)
            HudInfoLine("Ventana de la app", snapshot.display.appWindow.label(), SielzaText)
            HudInfoLine("Área de contenido", snapshot.display.contentArea.label(), SielzaMuted)
            HudInfoLine("Densidad lógica", snapshot.display.logicalDensityDpi.dpiLabel(), SielzaText)
            HudInfoLine("Panel nativo", snapshot.display.nativePanel.label(), SielzaMuted)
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
    prepSteps: List<PrepStep>,
    prepRecords: Int,
    onRegisterProfile: (PerformanceProfile) -> Unit,
    onLogPrep: () -> Unit,
    onOpenNotificationPolicy: () -> Unit,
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

        SectionHeader(
            title = "Preparación previa al juego",
            subtitle = "Acciones externas y autorizadas · no se toca el juego",
        )
        HudCard(borderColor = SielzaSecondary.copy(alpha = 0.3f)) {
            Text(
                text = "Revisa estos pasos antes de abrir Free Fire. Sielza no modifica APK, partidas, " +
                    "sensibilidad, macros, mira ni anti-cheat, y no suplanta el modelo del teléfono.",
                style = MaterialTheme.typography.bodySmall,
                color = SielzaMuted,
            )
            prepSteps.forEach { step ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "${step.id} · ${step.title}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = SielzaPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        StatusChip(
                            text = if (step.requiresUserAction) "Revisar" else "Informativo",
                            status = if (step.requiresUserAction) StatusState.EXPERIMENTAL else StatusState.AVAILABLE,
                        )
                    }
                    Text(step.detail, style = MaterialTheme.typography.bodySmall, color = SielzaText)
                }
            }
            GradientButton(
                text = "Registrar revisión de preparación",
                onClick = onLogPrep,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlineHudButton(
                text = "Permiso de notificaciones",
                onClick = onOpenNotificationPolicy,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = "Registros locales de preparación: $prepRecords. Solo se guarda qué pasos revisaste, sin datos personales.",
                style = MaterialTheme.typography.labelSmall,
                color = SielzaMuted,
            )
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
        SectionHeader(
            title = "Estado real de la beta",
            subtitle = "Clasificación por función · sin funciones simuladas como terminadas",
        )
        BetaCatalog.features.forEach { feature ->
            HudCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = feature.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SielzaText,
                        modifier = Modifier.weight(1f),
                    )
                    StatusChip(feature.status.label, betaStatusState(feature.status))
                }
                Text(feature.detail, style = MaterialTheme.typography.labelSmall, color = SielzaMuted)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}

private fun betaStatusState(status: BetaStatus): StatusState = when (status) {
    BetaStatus.IMPLEMENTADA_PROBADA -> StatusState.AVAILABLE
    BetaStatus.IMPLEMENTADA_PARCIAL -> StatusState.EXPERIMENTAL
    BetaStatus.EXPERIMENTAL -> StatusState.EXPERIMENTAL
    BetaStatus.BLOQUEADA -> StatusState.BLOCKED
    BetaStatus.PENDIENTE -> StatusState.UNKNOWN
}

@Composable
private fun ResolutionLabScreen(
    snapshot: DeviceSnapshot,
    detectedAt: Long,
    tx: ResolutionTransaction?,
    onTxChange: (ResolutionTransaction?) -> Unit,
    onRedetect: () -> Unit,
) {
    val baseOptions = remember(snapshot.display) { DisplayFactsMapper.baseOptions(snapshot.display) }
    var selectedBaseId by remember(snapshot.display) { mutableStateOf<String?>(null) }
    val input = remember(snapshot.display, selectedBaseId) {
        DisplayFactsMapper.toLabInput(snapshot.display, selectedBaseId)
    }
    val current = input.current
    val options = remember(input) { ResolutionCalculator.buildOptions(input) }
    // Si cambia el dispositivo o la configuración, se descarta la selección anterior.
    var selectedMode by remember(snapshot) { mutableStateOf(ResolutionMode.REDUCED) }
    val modeOptions = options.filter { it.mode == selectedMode }
    var selectedOptionId by remember(selectedMode, options) {
        mutableStateOf(modeOptions.firstOrNull()?.id)
    }
    val selectedOption = options.firstOrNull { it.id == selectedOptionId } ?: modeOptions.firstOrNull()
    val gate = ResolutionCalculator.applyGate(input, selectedOption)
    val evaluatedTx = ResolutionTransactionLogic.evaluateOnResume(tx, System.currentTimeMillis())
    val detectionTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(detectedAt))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionHeader(
            title = "Resolution Lab",
            subtitle = "Opciones generadas desde ESTE dispositivo · sin valores fijos de otro equipo",
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlineHudButton(
                text = "Volver a detectar",
                onClick = onRedetect,
                modifier = Modifier.weight(1f),
            )
            Text(
                "Última detección: $detectionTime",
                style = MaterialTheme.typography.labelSmall,
                color = SielzaMuted,
                modifier = Modifier.weight(1f),
            )
        }

        HudCard {
            Text("Base de cálculo detectada", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = SielzaText)
            Text(
                "Elige manualmente una configuración detectada en este equipo. Solo cambia las opciones " +
                    "mostradas por el laboratorio: no modifica la pantalla del teléfono.",
                style = MaterialTheme.typography.bodySmall,
                color = SielzaMuted,
            )
            if (baseOptions.isEmpty()) {
                Text("No disponible: Android no expuso bases válidas.", style = MaterialTheme.typography.bodySmall, color = SielzaWarning)
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    baseOptions.forEach { option ->
                        ModePill(
                            text = option.label,
                            selected = (selectedBaseId ?: baseOptions.first().id) == option.id,
                            onClick = { selectedBaseId = option.id },
                        )
                    }
                }
                HudInfoLine("Base elegida", input.baseSource, SielzaSecondary)
            }
        }

        HudCard {
            Text("Dispositivo detectado", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = SielzaText)
            HudInfoLine("Fabricante / modelo", "${snapshot.manufacturer} · ${snapshot.model}", SielzaText)
            HudInfoLine("Android", "API ${snapshot.apiLevel} · ${snapshot.androidRelease}", SielzaText)
            Text(
                "Cada dato se consulta al abrir la app y al pulsar “Volver a detectar”. " +
                    "Si Android no lo expone, aparece “No disponible”.",
                style = MaterialTheme.typography.labelSmall,
                color = SielzaMuted,
            )
        }

        if (evaluatedTx != null) {
            val txColor = when (evaluatedTx.status) {
                ResolutionTransactionStatus.CONFIRMED, ResolutionTransactionStatus.RESTORED -> SielzaSuccess
                ResolutionTransactionStatus.PENDING_CONFIRMATION -> SielzaWarning
                ResolutionTransactionStatus.ROLLBACK_REQUIRED, ResolutionTransactionStatus.FAILED -> SielzaDanger
            }
            HudCard(borderColor = txColor.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Transacción de resolución",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = txColor,
                    )
                    StatusChip(
                        text = when (evaluatedTx.status) {
                            ResolutionTransactionStatus.PENDING_CONFIRMATION -> "Pendiente"
                            ResolutionTransactionStatus.CONFIRMED -> "Confirmada"
                            ResolutionTransactionStatus.RESTORED -> "Restaurada"
                            ResolutionTransactionStatus.FAILED -> "Fallida"
                            ResolutionTransactionStatus.ROLLBACK_REQUIRED -> "Rollback"
                        },
                        status = when (evaluatedTx.status) {
                            ResolutionTransactionStatus.CONFIRMED, ResolutionTransactionStatus.RESTORED -> StatusState.AVAILABLE
                            ResolutionTransactionStatus.PENDING_CONFIRMATION -> StatusState.EXPERIMENTAL
                            ResolutionTransactionStatus.ROLLBACK_REQUIRED, ResolutionTransactionStatus.FAILED -> StatusState.BLOCKED
                        },
                    )
                }
                HudInfoLine("Original", evaluatedTx.original.label(), SielzaText)
                HudInfoLine("Objetivo", evaluatedTx.target.label(), SielzaText)
                Text(evaluatedTx.reason, style = MaterialTheme.typography.labelSmall, color = SielzaMuted)
                if (evaluatedTx.status == ResolutionTransactionStatus.ROLLBACK_REQUIRED) {
                    Text(
                        "La restauración automática real requiere un ejecutor verificado (Shizuku/ADB). " +
                            "Hasta entonces, no se inicia otra transacción.",
                        style = MaterialTheme.typography.labelSmall,
                        color = SielzaDanger,
                    )
                }
                if (evaluatedTx.status == ResolutionTransactionStatus.PENDING_CONFIRMATION) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        GradientButton(
                            text = "Confirmar pantalla OK",
                            onClick = { onTxChange(ResolutionTransactionLogic.confirm(evaluatedTx)) },
                            modifier = Modifier.weight(1f),
                        )
                        OutlineHudButton(
                            text = "Marcar restaurada",
                            onClick = { onTxChange(ResolutionTransactionLogic.markRestored(evaluatedTx)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        HudCard {
            Text("Pantalla detectada", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = SielzaText)
            HudInfoLine("A · Modo activo", (snapshot.display.activeMode?.label() ?: "No disponible"), SielzaPrimary)
            HudInfoLine("B · Ventana de la app", snapshot.display.appWindow.label(), SielzaText)
            HudInfoLine("C · Área de contenido", snapshot.display.contentArea.label(), SielzaText)
            HudInfoLine("D · Panel nativo", snapshot.display.nativePanel.label(), SielzaMuted)
            HudInfoLine("Densidad lógica", snapshot.display.logicalDensityDpi.dpiLabel(), SielzaText)
            HudInfoLine("Refresco activo", snapshot.display.activeRefreshRateHz.hzLabel(), SielzaText)
            HudInfoLine(
                "Modos compatibles",
                if (snapshot.display.supportedModes.isEmpty()) "No disponible"
                else snapshot.display.supportedModes.joinToString(" / ") { it.label() },
                SielzaMuted,
            )
            HudInfoLine("Base del Laboratorio", input.baseSource, SielzaSecondary)
            Text(
                "No confundas píxeles con dp: los tamaños anteriores son píxeles del modo/ventana; " +
                    "la densidad DPI es la escala lógica. El panel nativo solo se mostraría si pudiera verificarse.",
                style = MaterialTheme.typography.labelSmall,
                color = SielzaMuted,
            )
            if (!current.isValid) {
                Text(
                    "No disponible: este Android no permitió leer una base válida. No se generan opciones.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SielzaWarning,
                )
            }
        }

        SectionHeader(title = "Modos", subtitle = "Selecciona un modo para ver opciones compatibles")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                ResolutionMode.ORIGINAL to "Original",
                ResolutionMode.REDUCED to "Reducida",
                ResolutionMode.STRETCHED to "Estirada",
                ResolutionMode.DPI to "DPI",
            ).forEach { (mode, label) ->
                ModePill(
                    text = label,
                    selected = selectedMode == mode,
                    onClick = { selectedMode = mode },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        HudCard {
            Text(
                when (selectedMode) {
                    ResolutionMode.ORIGINAL -> "Restaurar / estado base"
                    ResolutionMode.REDUCED -> "Resolución reducida (misma relación)"
                    ResolutionMode.STRETCHED -> "Pantalla estirada (experimental, bloqueado)"
                    ResolutionMode.DPI -> "Densidad DPI"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = SielzaPrimary,
            )
            if (selectedMode == ResolutionMode.STRETCHED) {
                Text(
                    "Cambio de relación de aspecto para estudio de Free Fire, NO una reducción proporcional. " +
                        "Puede deformar, recortar o alterar la interfaz. No promete ventaja competitiva ni mejora garantizada. " +
                        "No modifica archivos del juego. Bloqueado por política/seguridad.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SielzaWarning,
                )
            }
            if (modeOptions.isEmpty()) {
                Text(
                    "No disponible para la base detectada en este dispositivo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SielzaWarning,
                )
            }
            modeOptions.forEach { option ->
                val selected = option.id == selectedOptionId
                val accent = when (option.compatibility) {
                    ResolutionCompatibility.COMPATIBLE -> SielzaSuccess
                    ResolutionCompatibility.EXPERIMENTAL -> SielzaWarning
                    ResolutionCompatibility.BLOCKED -> SielzaDanger
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) SielzaPrimary.copy(alpha = 0.08f) else Color.Transparent)
                        .border(1.dp, if (selected) SielzaPrimary.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
                        .clickable { selectedOptionId = option.id }
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(option.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = SielzaText, modifier = Modifier.weight(1f))
                        StatusChip(
                            text = when (option.compatibility) {
                                ResolutionCompatibility.COMPATIBLE -> "Compatible"
                                ResolutionCompatibility.EXPERIMENTAL -> "Experimental"
                                ResolutionCompatibility.BLOCKED -> "Bloqueado"
                            },
                            status = when (option.compatibility) {
                                ResolutionCompatibility.COMPATIBLE -> StatusState.AVAILABLE
                                ResolutionCompatibility.EXPERIMENTAL -> StatusState.EXPERIMENTAL
                                ResolutionCompatibility.BLOCKED -> StatusState.BLOCKED
                            },
                        )
                    }
                    Text(option.expectedEffect, style = MaterialTheme.typography.labelSmall, color = SielzaMuted)
                    if (option.warning.isNotBlank()) {
                        Text(option.warning, style = MaterialTheme.typography.labelSmall, color = accent)
                    }
                }
            }
        }

        selectedOption?.let { option ->
            HudCard(borderColor = SielzaSecondary.copy(alpha = 0.3f)) {
                Text("Vista previa / evaluación", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = SielzaText)
                HudInfoLine("Modo", modeLabel(option.mode), SielzaText)
                HudInfoLine("Resolución", "${option.widthPx} x ${option.heightPx}", SielzaPrimary)
                HudInfoLine(
                    "Factor aplicado",
                    option.scaleFactor?.let { String.format(Locale.getDefault(), "%.0f%%", it * 100f) } ?: "No aplica",
                    SielzaText,
                )
                HudInfoLine("Densidad", "${option.densityDpi} dpi", SielzaText)
                HudInfoLine("Aspecto", formatAspectRatio(option.widthPx, option.heightPx), SielzaText)
                HudInfoLine("Misma relación", if (option.sameAspectRatio) "Sí" else "No", if (option.sameAspectRatio) SielzaSuccess else SielzaWarning)
                HudInfoLine("Riesgo", option.risk.name, when (option.risk) { ResolutionRisk.BAJO -> SielzaSuccess; ResolutionRisk.MEDIO -> SielzaWarning; ResolutionRisk.ALTO -> SielzaDanger })
                Text(option.reason, style = MaterialTheme.typography.labelSmall, color = SielzaMuted)
                if (option.warning.isNotBlank()) {
                    Text(option.warning, style = MaterialTheme.typography.labelSmall, color = SielzaWarning)
                }
            }
        }

        HudCard(borderColor = if (gate.canApply) SielzaSuccess.copy(alpha = 0.4f) else SielzaDanger.copy(alpha = 0.35f)) {
            Text(
                if (gate.canApply) "Aplicación segura" else "No disponible / bloqueado",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = SielzaText,
            )
            Text(gate.reason, style = MaterialTheme.typography.bodySmall, color = if (gate.canApply) SielzaSuccess else SielzaMuted)
            Text(
                "Reglas: consultar estado actual, guardar original, crear transacción, rollback independiente de UI, " +
                    "confirmación explícita por Shizuku, restauración automática si no se confirma, registro de fecha/valores.",
                style = MaterialTheme.typography.labelSmall,
                color = SielzaMuted,
            )
            GradientButton(
                text = "Aplicar (deshabilitado por seguridad)",
                onClick = { /* No aplicar: gate/rollback no verificados */ },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlineHudButton(
                text = "Restaurar configuración original",
                onClick = { /* No aplicar sin executor verificado */ },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "Ningún cambio se aplica en esta versión: no hay Shizuku enlazado ni rollback verificado en laboratorio. " +
                    "No se toca la configuración de ningún dispositivo.",
                style = MaterialTheme.typography.labelSmall,
                color = SielzaMuted,
            )
        }

        SectionHeader(title = "Hz y FPS", subtitle = "No son lo mismo")
        HudCard {
            HudInfoLine("Base del Lab", if (current.isValid) "${current.widthPx}x${current.heightPx} · ${input.baseSource}" else "No disponible", SielzaText)
            HudInfoLine("Densidad lógica", snapshot.display.logicalDensityDpi.dpiLabel(), SielzaText)
            HudInfoLine("Hz de pantalla", snapshot.display.activeRefreshRateHz.hzLabel(), SielzaPrimary)
            HudInfoLine("FPS reales del juego", "No medidos (requiere spike técnico)", SielzaMuted)
            Text(
                "Una pantalla de 120 Hz no significa que el juego llegue a 120 FPS. " +
                    "Sielza no promete 120/144 FPS ni modifica el identificador del modelo para desbloquear opciones del juego.",
                style = MaterialTheme.typography.bodySmall,
                color = SielzaMuted,
            )
        }

        SectionHeader(title = "BlueStacks (PC)", subtitle = "Guía informativa, no control remoto")
        HudCard(borderColor = SielzaSecondary.copy(alpha = 0.3f)) {
            Text(
                "Sielza es una app Android nativa. No controla Windows ni BlueStacks directamente.",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = SielzaWarning,
            )
            BlueStacksGuideItem("Resolución", "En BlueStacks: Configuración > Pantalla. Elige una resolución que tu monitor y GPU soporten.")
            BlueStacksGuideItem("Relación de aspecto", "Mantén la relación nativa o la del juego. Estirar puede deformar la imagen.")
            BlueStacksGuideItem("DPI / tamaño", "Ajusta DPI en Android/BlueStacks solo si la UI queda pequeña o grande; no cambia FPS del juego.")
            BlueStacksGuideItem("Hz vs FPS", "Los Hz son del monitor; los FPS los genera el juego/PC. No son lo mismo.")
            BlueStacksGuideItem("Compatibilidad", "Si bajas resolución en PC, puede mejorar carga; verifica estabilidad y legibilidad.")
            Text(
                "No se implementa DLL, inyección, modificación del ejecutable, manipulación de archivos del juego ni hacks de gráficos.",
                style = MaterialTheme.typography.labelSmall,
                color = SielzaMuted,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun BlueStacksGuideItem(title: String, detail: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = SielzaPrimary)
        Text(detail, style = MaterialTheme.typography.labelSmall, color = SielzaMuted)
    }
}

private fun modeLabel(mode: ResolutionMode): String = when (mode) {
    ResolutionMode.ORIGINAL -> "Original"
    ResolutionMode.REDUCED -> "Reducida"
    ResolutionMode.STRETCHED -> "Estirada"
    ResolutionMode.DPI -> "Densidad DPI"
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
