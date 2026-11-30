OpenAI Codex v0.171.0-alpha.13.2
--------
workdir: C:\Users\Sebastian\Documents\Default Project\sielza-android-optimizer
model: gpt-6-luna
provider: openai
approval: never
sandbox: read-only
reasoning effort: none
reasoning summaries: none
session id: 01a22eb3-0b27-7f12-b0e3-b955dbd009da
--------
user
# Prompt para revisi├│n IA ΓÇö Tanda 17 (Sielza Android Optimizer)

Eres revisor de producto y de UI para una app Android nativa en Kotlin + Jetpack Compose.

## Proyecto
**Sielza Android Optimizer** (`com.sielza.optimizer.android`), optimizador para Android de gama baja/media con foco en Free Fire y Free Fire Max. minSdk 24, target 35. Versi├│n actual: solo lectura, no aplica cambios reales al sistema.

## Reglas duras (no negociables)
- Nada de placebos ni m├⌐tricas inventadas.
- No prometer FPS ni 120/144 Hz.
- Sin root, sin exploits, sin modificar el juego, sin DLLs/texturas/mod APKs.
- Sin overlay todav├¡a, sin macros, sin keymap, sin crosshair.
- Todo cambio del sistema debe ser reversible; hoy la app NO aplica cambios.
- La app no tiene permiso `INTERNET` y no usa analytics.

## Est├⌐tica buscada por el usuario
"Game booster" ne├│n tipo **GG Space / Game Turbo**: fondo casi negro, cyan y violeta, anillo grande con n├║mero, tarjetas de vidrio oscuro, bot├│n grande brillante, pesta├▒as abajo. Pero con identidad propia de Sielza (no clonar nombre, iconos ni capturas).

## C├│digo actual (l├⌐elo t├║ si puedes)
- `android/app/src/main/java/com/sielza/optimizer/android/MainActivity.kt` ΓÇö navegaci├│n por pesta├▒as Inicio/Monitor/Juegos/Historial; pantallas Home, Monitor, Juegos, Historial.
- `android/app/src/main/java/com/sielza/optimizer/android/ui/components/HudComponents.kt` ΓÇö HudBackground, HudCard, GradientButton, OutlineHudButton, SectionHeader, HeroRing, MiniMetric, SummaryTile, HudInfoLine, HudBottomBar, TabIcon.
- `android/app/src/main/java/com/sielza/optimizer/android/ui/theme/Theme.kt` ΓÇö tokens de color.
- `android/app/src/main/java/com/sielza/optimizer/android/core/detection/DeviceDetector.kt` y `DeviceSnapshot.kt`.
- `android/app/src/main/java/com/sielza/optimizer/android/domain/HealthGauge.kt`.

## Qu├⌐ quiero de ti
Responde en **espa├▒ol**, en bullets, **m├íximo 450 palabras**:

1. **8 mejoras concretas de layout y jerarqu├¡a visual** para que se sienta un producto gamer y no una pantalla de depuraci├│n. Nada gen├⌐rico: di qu├⌐ composable cambia y c├│mo.
2. **M├⌐tricas REALES de solo lectura** que se puedan a├▒adir sin root ni Shizuku (almacenamiento, tasa de refresco actual, n├║cleos de CPU, uptime, etc.) y **c├│mo leerlas** en API 24+ de forma segura.
3. **3 riesgos** de que la UI se vea falsa, sobrecargada o "de mentira".
4. **Qu├⌐ NO har├¡as** aunque quede bonito.

No propongas funciones de ventaja competitiva. No propongas overlay. S├⌐ espec├¡fico y breve.


codex
Voy a revisar primero los composables y la navegaci├│n actuales para anclar las recomendaciones en la UI real del proyecto.
exec
"C:\\Users\\Sebastian\\AppData\\Local\\Microsoft\\WindowsApps\\Microsoft.PowerShell_8wekyb3d8bbwe\\pwsh.exe" -Command 'Get-Content android/app/src/main/java/com/sielza/optimizer/android/MainActivity.kt; Get-Content android/app/src/main/java/com/sielza/optimizer/android/ui/components/HudComponents.kt; Get-Content android/app/src/main/java/com/sielza/optimizer/android/ui/theme/Theme.kt; Get-Content android/app/src/main/java/com/sielza/optimizer/android/core/detection/DeviceDetector.kt; Get-Content android/app/src/main/java/com/sielza/optimizer/android/core/detection/DeviceSnapshot.kt; Get-Content android/app/src/main/java/com/sielza/optimizer/android/domain/HealthGauge.kt' in C:\Users\Sebastian\Documents\Default Project\sielza-android-optimizer
 succeeded in 565ms:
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
                status = "REGISTRADO - SIN CAMBIOS REALES AAsN",
            ),
        )
        history = rollbackStore.history()
    }
    val onRestore: () -> Unit = {
        history.lastOrNull()?.let { last ->
            rollbackStore.save(last.copy(status = "PENDIENTE DE RESTAURACIA"N MANUAL"))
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
                text = "${snapshot.model} A∩┐╜ ${tierLabel(tier)}",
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
                        text = "${snapshot.brand} A∩┐╜ Android ${snapshot.androidRelease} (API ${snapshot.apiLevel})",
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
                Text("AsLTIMA LECTURA", style = MaterialTheme.typography.labelMedium, color = SielzaMuted)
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
                    label = "BaterA-a",
                    value = health.batteryPercent?.let { "$it%" } ?: "N/D",
                    accent = toneColor(battery.tone),
                    modifier = Modifier.weight(1f),
                )
                MiniMetric(
                    label = "Temp.",
                    value = health.batteryTemperatureC?.let { String.format(Locale.getDefault(), "%.1fA∩┐╜", it) } ?: "N/D",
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
                text = if (sessionStart == null) "Iniciar mediciA3n" else "Midiendo∩┐╜?∩┐╜",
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
                subtitle = if (history.isEmpty()) "Sin registros" else "RestauraciA3n",
                accent = SielzaSecondary,
                onClick = { onNavigate(HudTab.HISTORIAL) },
                modifier = Modifier.weight(1f),
            )
        }

        Text(
            text = "Esta versiA3n no aplica cambios reales al sistema. El monitor solo mide; los perfiles solo registran.",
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
            subtitle = "Nivel 1 A∩┐╜ solo lectura, sin internet",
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
                "BaterA-a",
                health.batteryPercent?.let { p ->
                    buildString {
                        append("$p%")
                        if (health.batteryCharging) append(" A∩┐╜ cargando")
                    }
                } ?: "No disponible",
                SielzaText,
            )
            HudInfoLine(
                "Temperatura",
                health.batteryTemperatureC?.let {
                    String.format(Locale.getDefault(), "%.1f A∩┐╜C", it)
                } ?: "No disponible",
                SielzaText,
            )
            HudInfoLine(
                "Estado tAcrmico",
                health.thermalLabel,
                if (health.thermalStatus != null && health.thermalStatus > 0) SielzaWarning else SielzaSuccess,
            )
            HudInfoLine(
                "Margen tAcrmico",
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
                text = if (sessionStart == null) "Iniciar mediciA3n" else "Midiendo∩┐╜?∩┐╜",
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
            subtitle = "SegA∩┐╜n lo que el sistema expone",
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
            subtitle = "Vista previa A∩┐╜ nada se aplica",
        )
        HudCard {
            if (plan.included.isEmpty()) {
                Text(
                    text = "Ninguna acciA3n incluida con las capacidades actuales.",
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
            subtitle = "GuA-a manual A∩┐╜ no cambia el juego",
        )
        HudCard {
            Text(
                text = "CA∩┐╜mbialos tA∩┐╜ dentro de Free Fire. La app no toca el juego ni sus archivos.",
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
                        text = "∩┐╜+' ${recommendation.value}",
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
            subtitle = "Solo registran intenciA3n; no aplican cambios",
        )
        if (profiles.isEmpty()) {
            HudCard {
                Text(
                    text = "No se detectA3 Free Fire ni Free Fire Max.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SielzaText,
                )
                Text(
                    text = "Los perfiles aparecerA∩┐╜n cuando el juego estAc instalado.",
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
            title = "Historial y restauraciA3n",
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
                    text = "Los perfiles que registres aparecerA∩┐╜n aquA-.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SielzaMuted,
                )
            }
        } else {
            history.forEach { record ->
                HistoryCard(record = record)
            }
            OutlineHudButton(
                text = "Marcar A∩┐╜ltimo cambio para restaurar",
                onClick = onRestore,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Text(
            text = "Esta versiA3n no aplica cambios reales al sistema. El monitor solo mide; los perfiles solo registran.",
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
                text = "MediciA3n en curso",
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
        GradientButton(text = "Cerrar mediciA3n", onClick = onClose, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun ComparisonCard(comparison: List<MetricDelta>) {
    HudCard {
        Text(
            text = "Comparativa antes / despuAcs",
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
                text = "Sin cambio detectable en las mActricas medidas.",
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
            text = "Riesgo ${profile.risk} A∩┐╜ " +
                (if (profile.requiresShizuku) "Requiere Shizuku" else "Sin Shizuku") + " A∩┐╜ " +
                (if (profile.reversible) "Reversible" else "Sin reversiA3n"),
            style = MaterialTheme.typography.labelSmall,
            color = if (profile.requiresShizuku) SielzaWarning else SielzaSuccess,
        )
        Text("Cambios previstos", style = MaterialTheme.typography.labelMedium, color = SielzaMuted)
        profile.changes.forEach { change ->
            Text(
                text = "∩┐╜?∩┐╜ $change",
                style = MaterialTheme.typography.bodySmall,
                color = SielzaText,
            )
        }
        Text(
            text = "Solo registra la intenciA3n; no aplica cambios.",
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
    ProfileMode.BATERIA -> "BaterA-a"
}

private fun formatDelta(delta: MetricDelta): String {
    val isThermal = delta.name == "Estado tAcrmico"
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
    return "${delta.name}: $before ∩┐╜+' $after$unit ($verdict)"
}

private fun capabilityLabel(capability: Capability): String = when (capability) {
    Capability.MONITOR_SALUD -> "Monitor de salud"
    Capability.DND -> "Modo no disturbar"
    Capability.ANIMACIONES_SISTEMA -> "Animaciones del sistema"
    Capability.REFRESH_RATE -> "Tasa de refresco"
    Capability.RESOLUCION_PANTALLA -> "ResoluciA3n de pantalla"
    Capability.FPS_JUEGO -> "FPS del juego"
    Capability.PERFILES_JUEGO -> "Perfiles de juego"
    Capability.SHIZUKU -> "Shizuku"
}
package com.sielza.optimizer.android.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sielza.optimizer.android.domain.MotionLevel
import com.sielza.optimizer.android.ui.theme.SielzaBg
import com.sielza.optimizer.android.ui.theme.SielzaMuted
import com.sielza.optimizer.android.ui.theme.SielzaPrimary
import com.sielza.optimizer.android.ui.theme.SielzaSecondary
import com.sielza.optimizer.android.ui.theme.SielzaSurface
import com.sielza.optimizer.android.ui.theme.SielzaSurfaceHigh
import com.sielza.optimizer.android.ui.theme.SielzaText
import kotlin.math.roundToInt

/** PestaA∩┐╜as de la app. */
enum class HudTab(val label: String) {
    INICIO("Inicio"),
    MONITOR("Monitor"),
    JUEGOS("Juegos"),
    HISTORIAL("Historial"),
}

/**
 * Fondo HUD: gradiente oscuro, dos brillos suaves y rejilla estA∩┐╜tica.
 * En gama baja (REDUCED) los brillos bajan de intensidad para no gastar.
 */
@Composable
fun HudBackground(motionLevel: MotionLevel, modifier: Modifier = Modifier) {
    val glow = if (motionLevel == MotionLevel.REDUCED) 0.06f else 0.12f
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF080C1A), SielzaBg, Color(0xFF03050B)),
            ),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(SielzaPrimary.copy(alpha = glow), Color.Transparent),
                center = Offset(size.width * 0.5f, size.height * 0.04f),
                radius = size.width * 1.1f,
            ),
            radius = size.width * 1.1f,
            center = Offset(size.width * 0.5f, size.height * 0.04f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(SielzaSecondary.copy(alpha = glow), Color.Transparent),
                center = Offset(size.width * 1.05f, size.height * 0.9f),
                radius = size.width * 0.9f,
            ),
            radius = size.width * 0.9f,
            center = Offset(size.width * 1.05f, size.height * 0.9f),
        )
        val step = 52.dp.toPx()
        val gridColor = Color.White.copy(alpha = 0.028f)
        var x = step
        while (x < size.width) {
            drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), 1f)
            x += step
        }
        var y = step
        while (y < size.height) {
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), 1f)
            y += step
        }
    }
}

/** Tarjeta base del HUD: fondo oscuro, borde neA3n tenue y esquinas redondeadas. */
@Composable
fun HudCard(
    modifier: Modifier = Modifier,
    borderColor: Color = SielzaPrimary.copy(alpha = 0.16f),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(SielzaSurface)
            .border(1.dp, borderColor, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

/** BotA3n principal con gradiente cyan∩┐╜+'violeta. */
@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(SielzaPrimary, SielzaSecondary)))
            .clickable(onClick = onClick)
            .padding(vertical = 15.dp, horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = Color(0xFF041014),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
    }
}

/** BotA3n secundario con borde neA3n. */
@Composable
fun OutlineHudButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .border(1.dp, SielzaPrimary.copy(alpha = 0.55f), shape)
            .clickable(onClick = onClick)
            .padding(vertical = 15.dp, horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = SielzaPrimary,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
    }
}

/** Encabezado de secciA3n con barra de acento vertical. */
@Composable
fun SectionHeader(title: String, subtitle: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(width = 4.dp, height = 22.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Brush.verticalGradient(listOf(SielzaPrimary, SielzaSecondary))),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SielzaText,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = SielzaMuted,
                )
            }
        }
    }
}

/** Anillo grande central con valor en monoespaciada. */
@Composable
fun HeroRing(
    fraction: Float,
    centerValue: String,
    centerLabel: String,
    tone: Color,
    motionLevel: MotionLevel,
    modifier: Modifier = Modifier,
    ringSize: Int = 168,
) {
    val target = fraction.coerceIn(0f, 1f)
    val progress = if (motionLevel == MotionLevel.REDUCED) {
        target
    } else {
        animateFloatAsState(
            targetValue = target,
            animationSpec = tween(durationMillis = 420),
            label = "hero-ring",
        ).value
    }

    Box(modifier = modifier.size(ringSize.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 13.dp.toPx()
            val inset = stroke / 2f + 6.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)
            drawArc(
                color = SielzaSurfaceHigh,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            if (progress > 0f) {
                drawArc(
                    color = tone.copy(alpha = 0.22f),
                    startAngle = 135f,
                    sweepAngle = 270f * progress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke + 9.dp.toPx(), cap = StrokeCap.Round),
                )
                drawArc(
                    color = tone,
                    startAngle = 135f,
                    sweepAngle = 270f * progress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerValue,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = tone,
            )
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.labelMedium,
                color = SielzaMuted,
            )
        }
    }
}

/** MActrica compacta (baterA-a / temperatura) en una tarjeta pequeA∩┐╜a. */
@Composable
fun MiniMetric(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(SielzaSurfaceHigh)
            .border(1.dp, accent.copy(alpha = 0.28f), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = SielzaMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = accent,
        )
    }
}

/** Tarjeta-resumen que ademA∩┐╜s navega a otra pestaA∩┐╜a. */
@Composable
fun SummaryTile(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(SielzaSurface)
            .border(1.dp, accent.copy(alpha = 0.2f), shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = title, style = MaterialTheme.typography.labelMedium, color = SielzaMuted)
            Text(text = "∩┐╜?∩┐╜", style = MaterialTheme.typography.titleLarge, color = accent)
        }
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = accent,
        )
        Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = SielzaMuted)
    }
}

/** Fila etiqueta ∩┐╜+' valor con valor monoespaciado. */
@Composable
fun HudInfoLine(
    label: String,
    value: String,
    accent: Color = SielzaText,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = SielzaMuted,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace,
            color = accent,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.4f),
        )
    }
}

/** Barra de navegaciA3n inferior. */
@Composable
fun HudBottomBar(
    selected: HudTab,
    onSelect: (HudTab) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().background(Color(0xF20B1020))) {
        HorizontalDivider(thickness = 1.dp, color = SielzaPrimary.copy(alpha = 0.14f))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HudTab.entries.forEach { tab ->
                val active = tab == selected
                val tint = if (active) SielzaPrimary else SielzaMuted
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(tab) }
                        .padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    TabIcon(tab = tab, tint = tint)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        color = tint,
                    )
                }
            }
        }
    }
}

/** A?conos de lA-nea dibujados a mano (sin dependencias extra). */
@Composable
fun TabIcon(tab: HudTab, tint: Color) {
    Canvas(modifier = Modifier.size(24.dp)) {
        val s = size.minDimension
        val w = 2.dp.toPx()
        val stroke = Stroke(width = w, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (tab) {
            HudTab.INICIO -> {
                val path = Path().apply {
                    moveTo(s * 0.15f, s * 0.46f)
                    lineTo(s * 0.5f, s * 0.16f)
                    lineTo(s * 0.85f, s * 0.46f)
                    moveTo(s * 0.26f, s * 0.42f)
                    lineTo(s * 0.26f, s * 0.84f)
                    lineTo(s * 0.74f, s * 0.84f)
                    lineTo(s * 0.74f, s * 0.42f)
                }
                drawPath(path, tint, style = stroke)
            }
            HudTab.MONITOR -> {
                val path = Path().apply {
                    moveTo(s * 0.08f, s * 0.5f)
                    lineTo(s * 0.3f, s * 0.5f)
                    lineTo(s * 0.4f, s * 0.24f)
                    lineTo(s * 0.6f, s * 0.76f)
                    lineTo(s * 0.7f, s * 0.5f)
                    lineTo(s * 0.92f, s * 0.5f)
                }
                drawPath(path, tint, style = stroke)
            }
            HudTab.JUEGOS -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(s * 0.1f, s * 0.3f),
                    size = Size(s * 0.8f, s * 0.42f),
                    cornerRadius = CornerRadius(s * 0.16f),
                    style = stroke,
                )
                val path = Path().apply {
                    moveTo(s * 0.44f, s * 0.4f)
                    lineTo(s * 0.64f, s * 0.51f)
                    lineTo(s * 0.44f, s * 0.62f)
                    close()
                }
                drawPath(path, tint, style = Stroke(width = w, join = StrokeJoin.Round))
            }
            HudTab.HISTORIAL -> {
                drawArc(
                    color = tint,
                    startAngle = -50f,
                    sweepAngle = 300f,
                    useCenter = false,
                    topLeft = Offset(s * 0.18f, s * 0.18f),
                    size = Size(s * 0.64f, s * 0.64f),
                    style = stroke,
                )
                drawLine(tint, Offset(s * 0.5f, s * 0.16f), Offset(s * 0.5f, s * 0.34f), w, cap = StrokeCap.Round)
                drawLine(tint, Offset(s * 0.5f, s * 0.16f), Offset(s * 0.34f, s * 0.24f), w, cap = StrokeCap.Round)
            }
        }
    }
}

/** Texto grande de porcentaje para el anillo (helper reutilizable). */
fun fractionToPercent(fraction: Float): String = "${(fraction * 100f).roundToInt()}%"
package com.sielza.optimizer.android.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Paleta del HUD. Tokens expuestos para gradientes y dibujos directos. */
val SielzaBg = Color(0xFF05070F)
val SielzaSurface = Color(0xFF0B1020)
val SielzaSurfaceHigh = Color(0xFF121A30)
val SielzaPrimary = Color(0xFF00E5FF)
val SielzaSecondary = Color(0xFF7C4DFF)
val SielzaSuccess = Color(0xFFB6FF3B)
val SielzaWarning = Color(0xFFFFB020)
val SielzaDanger = Color(0xFFFF4D6D)
val SielzaText = Color(0xFFE6F1FF)
val SielzaMuted = Color(0xFF8FA3BF)

private val SielzaColors = darkColorScheme(
    primary = SielzaPrimary,
    onPrimary = Color(0xFF001418),
    secondary = SielzaSecondary,
    onSecondary = Color(0xFFF4EEFF),
    tertiary = SielzaSuccess,
    background = SielzaBg,
    onBackground = SielzaText,
    surface = SielzaSurface,
    onSurface = SielzaText,
    surfaceVariant = SielzaSurfaceHigh,
    onSurfaceVariant = SielzaMuted,
    error = SielzaDanger,
    onError = Color(0xFF2A0008),
)

@Composable
fun SielzaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SielzaColors,
        content = content,
    )
}
package com.sielza.optimizer.android.core.detection

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display

class DeviceDetector(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    fun detect(): DeviceSnapshot {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        @SuppressLint("NewApi")
        activityManager.getMemoryInfo(memoryInfo)

        val refreshRates = readRefreshRates()
        val displayMetrics = context.resources.displayMetrics

        return DeviceSnapshot(
            manufacturer = safeValue(Build.MANUFACTURER),
            brand = safeValue(Build.BRAND),
            model = safeValue(Build.MODEL),
            device = safeValue(Build.DEVICE),
            product = safeValue(Build.PRODUCT),
            androidRelease = safeValue(Build.VERSION.RELEASE),
            apiLevel = Build.VERSION.SDK_INT,
            totalMemoryMb = bytesToMb(memoryInfo.totalMem),
            availableMemoryMb = bytesToMb(memoryInfo.availMem),
            memoryThresholdMb = bytesToMb(memoryInfo.threshold),
            lowMemory = memoryInfo.lowMemory,
            refreshRatesHz = refreshRates,
            displayWidthPx = displayMetrics.widthPixels,
            displayHeightPx = displayMetrics.heightPixels,
            displayDensityDpi = displayMetrics.densityDpi,
            shizukuPackageInstalled = isPackageInstalled(SHIZUKU_PACKAGE),
            freeFireInstalled = isPackageInstalled(FREE_FIRE_PACKAGE),
            freeFireMaxInstalled = isPackageInstalled(FREE_FIRE_MAX_PACKAGE),
        )
    }

    private fun readRefreshRates(): List<Float> {
        return try {
            val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
            val displays = displayManager.displays
            if (displays.isEmpty()) return emptyList()

            val rates = mutableSetOf<Float>()
            for (display in displays) {
                for (mode in display.supportedModes) {
                    if (mode.refreshRate > 0f) {
                        rates += mode.refreshRate
                    }
                }
            }
            rates.sorted()
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun isPackageInstalled(packageName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        } catch (_: Throwable) {
            false
        }
    }

    private fun bytesToMb(bytes: Long): Long {
        if (bytes <= 0L) return 0L
        return bytes / (1024L * 1024L)
    }

    private fun safeValue(value: String?): String {
        return value?.takeIf { it.isNotBlank() } ?: "No disponible"
    }

    private companion object {
        const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
        const val FREE_FIRE_PACKAGE = "com.dts.freefireth"
        const val FREE_FIRE_MAX_PACKAGE = "com.dts.freefiremax"
    }
}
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
package com.sielza.optimizer.android.domain

import java.util.Locale
import kotlin.math.roundToInt

/** Tono visual de un gauge del HUD. No implica ninguna acciA3n sobre el sistema. */
enum class GaugeTone { OK, WARN, DANGER, NEUTRAL }

data class GaugeReading(
    /** Valor normalizado 0..1 para dibujar el arco. */
    val fraction: Float,
    /** Texto legible para el usuario. */
    val displayValue: String,
    val tone: GaugeTone,
)

/**
 * Traduce mActricas reales del monitor a valores dibujables en el HUD.
 * Dominio puro: sin Android, sin Compose y sin efectos secundarios.
 */
object HealthGaugeCalculator {

    fun ram(availableMb: Long, totalMb: Long): GaugeReading {
        if (totalMb <= 0L) return GaugeReading(0f, "N/D", GaugeTone.NEUTRAL)
        val fraction = (availableMb.toFloat() / totalMb.toFloat()).coerceIn(0f, 1f)
        val tone = when {
            fraction < 0.15f -> GaugeTone.DANGER
            fraction < 0.25f -> GaugeTone.WARN
            else -> GaugeTone.OK
        }
        return GaugeReading(
            fraction = fraction,
            displayValue = "${(fraction * 100f).roundToInt()} % libre",
            tone = tone,
        )
    }

    fun battery(percent: Int?, charging: Boolean): GaugeReading {
        if (percent == null) return GaugeReading(0f, "N/D", GaugeTone.NEUTRAL)
        val clamped = percent.coerceIn(0, 100)
        val tone = when {
            charging -> GaugeTone.OK
            clamped <= 15 -> GaugeTone.DANGER
            clamped <= 30 -> GaugeTone.WARN
            else -> GaugeTone.OK
        }
        val text = if (charging) "$clamped % (cargando)" else "$clamped %"
        return GaugeReading(clamped / 100f, text, tone)
    }

    fun temperature(celsius: Float?): GaugeReading {
        if (celsius == null || !celsius.isFinite()) {
            return GaugeReading(0f, "N/D", GaugeTone.NEUTRAL)
        }
        // Rango visual 20..60 A∩┐╜C. Fuera de rango se recorta, no se inventa.
        val fraction = ((celsius - 20f) / 40f).coerceIn(0f, 1f)
        val tone = when {
            celsius < 38f -> GaugeTone.OK
            celsius < 45f -> GaugeTone.WARN
            else -> GaugeTone.DANGER
        }
        return GaugeReading(
            fraction = fraction,
            displayValue = String.format(Locale.getDefault(), "%.1f A∩┐╜C", celsius),
            tone = tone,
        )
    }
}

codex
- **8 mejoras concretas de layout y jerarqu├¡a visual**
  1. En `HomeScreen`, cambia la primera tarjeta de ΓÇ£DISPOSITIVOΓÇ¥ por una cabecera compacta con modelo y Android; evita repetir esos datos en el `HudTopBar`.
  2. En la tarjeta ΓÇ£├ÜLTIMA LECTURAΓÇ¥, usa `HeroRing` para una sola m├⌐trica principal ΓÇöpor ejemplo, RAM disponibleΓÇö y rot├║lala claramente como lectura del sistema, no como puntuaci├│n de rendimiento.
  3. Agrupa bater├¡a y temperatura en dos `MiniMetric` bajo el anillo; deja sus unidades y estado visibles y usa el color como apoyo, no como ├║nico indicador.
  4. Coloca un bot├│n principal de actualizar lectura junto al resumen y enl├ízalo a `onRefresh`; evita que parezca que optimiza el tel├⌐fono.
  5. En `MonitorScreen`, da prioridad a la medici├│n manual y a la comparaci├│n real antes/despu├⌐s; muestra ΓÇ£sin medici├│nΓÇ¥ hasta que existan ambos puntos.
  6. En `GamesScreen`, separa recomendaciones de ajustes del juego de perfiles registrados. A├▒ade a cada recomendaci├│n el motivo y el nivel del dispositivo al que aplica.
  7. En `HistoryScreen`, distingue registros informativos de cambios aplicados; como la app es de solo lectura, no presentes ΓÇ£restaurarΓÇ¥ como una acci├│n efectiva del sistema.
  8. En `HudBottomBar`, conserva las cuatro pesta├▒as, pero resalta la activa con una pastilla sutil y mejora el ├írea t├íctil; reduce bordes y acentos repetidos en `HudCard` para dar m├ís aire al contenido.

- **M├⌐tricas reales de solo lectura**
  - **Almacenamiento disponible:** `StatFs(Environment.getDataDirectory().path)`; presenta bloques disponibles y total del volumen, aclarando que es almacenamiento del dispositivo.
  - **Frecuencia de pantalla actual:** `Display.refreshRate` de `WindowManager.defaultDisplay` en API 24+ (deprecado pero disponible); `DisplayManager`/`Display.getRefreshRate()` como alternativa seg├║n versi├│n. No confundas tasa actual con modos soportados, que ya aparecen en `refreshRatesHz`.
  - **N├║cleos de CPU:** `Runtime.getRuntime().availableProcessors()` como conteo visible para la app; evita leer `/proc` como garant├¡a de datos completos.
  - **Uptime:** `SystemClock.elapsedRealtime()`; mostrar tiempo desde el ├║ltimo arranque, no como m├⌐trica de salud.
  - **RAM:** `ActivityManager.getMemoryInfo()` ya alimenta el monitor. Etiqueta ΓÇ£disponible para el sistemaΓÇ¥; no equivale a RAM libre para el juego.
  - Todas son lecturas locales y no requieren permisos especiales, root, Shizuku ni `INTERNET`. Captura errores y muestra ΓÇ£No disponibleΓÇ¥; no sustituyas datos ausentes por estimaciones.

- **3 riesgos**
  - El anillo puede parecer una puntuaci├│n inventada si mezcla RAM, bater├¡a y temperatura o no explica qu├⌐ representa.
  - Muchos n├║meros, bordes brillantes y etiquetas t├⌐cnicas pueden hacer que Inicio parezca un panel de depuraci├│n.
  - ΓÇ£PerfilΓÇ¥, ΓÇ£medici├│nΓÇ¥ o ΓÇ£restaurarΓÇ¥ pueden sugerir cambios reales mientras la app no aplica ninguno.

- **Qu├⌐ no har├¡a**
  - No mostrar├¡a FPS, temperatura de CPU/GPU ni ΓÇ£latenciaΓÇ¥ sin una fuente fiable y compatible.
  - No usar├¡a barras o porcentajes de ΓÇ£boostΓÇ¥, ΓÇ£potenciaΓÇ¥ o rendimiento estimado.
  - No a├▒adir├¡a animaciones que simulen escaneo, limpieza o aceleraci├│n, ni acciones de sistema que parezcan ejecutarse.
  - No a├▒adir├¡a overlay, macros, keymap, crosshair ni funciones que interact├║en con Free Fire.
tokens used
11,746
- **8 mejoras concretas de layout y jerarqu├¡a visual**
  1. En `HomeScreen`, cambia la primera tarjeta de ΓÇ£DISPOSITIVOΓÇ¥ por una cabecera compacta con modelo y Android; evita repetir esos datos en el `HudTopBar`.
  2. En la tarjeta ΓÇ£├ÜLTIMA LECTURAΓÇ¥, usa `HeroRing` para una sola m├⌐trica principal ΓÇöpor ejemplo, RAM disponibleΓÇö y rot├║lala claramente como lectura del sistema, no como puntuaci├│n de rendimiento.
  3. Agrupa bater├¡a y temperatura en dos `MiniMetric` bajo el anillo; deja sus unidades y estado visibles y usa el color como apoyo, no como ├║nico indicador.
  4. Coloca un bot├│n principal de actualizar lectura junto al resumen y enl├ízalo a `onRefresh`; evita que parezca que optimiza el tel├⌐fono.
  5. En `MonitorScreen`, da prioridad a la medici├│n manual y a la comparaci├│n real antes/despu├⌐s; muestra ΓÇ£sin medici├│nΓÇ¥ hasta que existan ambos puntos.
  6. En `GamesScreen`, separa recomendaciones de ajustes del juego de perfiles registrados. A├▒ade a cada recomendaci├│n el motivo y el nivel del dispositivo al que aplica.
  7. En `HistoryScreen`, distingue registros informativos de cambios aplicados; como la app es de solo lectura, no presentes ΓÇ£restaurarΓÇ¥ como una acci├│n efectiva del sistema.
  8. En `HudBottomBar`, conserva las cuatro pesta├▒as, pero resalta la activa con una pastilla sutil y mejora el ├írea t├íctil; reduce bordes y acentos repetidos en `HudCard` para dar m├ís aire al contenido.

- **M├⌐tricas reales de solo lectura**
  - **Almacenamiento disponible:** `StatFs(Environment.getDataDirectory().path)`; presenta bloques disponibles y total del volumen, aclarando que es almacenamiento del dispositivo.
  - **Frecuencia de pantalla actual:** `Display.refreshRate` de `WindowManager.defaultDisplay` en API 24+ (deprecado pero disponible); `DisplayManager`/`Display.getRefreshRate()` como alternativa seg├║n versi├│n. No confundas tasa actual con modos soportados, que ya aparecen en `refreshRatesHz`.
  - **N├║cleos de CPU:** `Runtime.getRuntime().availableProcessors()` como conteo visible para la app; evita leer `/proc` como garant├¡a de datos completos.
  - **Uptime:** `SystemClock.elapsedRealtime()`; mostrar tiempo desde el ├║ltimo arranque, no como m├⌐trica de salud.
  - **RAM:** `ActivityManager.getMemoryInfo()` ya alimenta el monitor. Etiqueta ΓÇ£disponible para el sistemaΓÇ¥; no equivale a RAM libre para el juego.
  - Todas son lecturas locales y no requieren permisos especiales, root, Shizuku ni `INTERNET`. Captura errores y muestra ΓÇ£No disponibleΓÇ¥; no sustituyas datos ausentes por estimaciones.

- **3 riesgos**
  - El anillo puede parecer una puntuaci├│n inventada si mezcla RAM, bater├¡a y temperatura o no explica qu├⌐ representa.
  - Muchos n├║meros, bordes brillantes y etiquetas t├⌐cnicas pueden hacer que Inicio parezca un panel de depuraci├│n.
  - ΓÇ£PerfilΓÇ¥, ΓÇ£medici├│nΓÇ¥ o ΓÇ£restaurarΓÇ¥ pueden sugerir cambios reales mientras la app no aplica ninguno.

- **Qu├⌐ no har├¡a**
  - No mostrar├¡a FPS, temperatura de CPU/GPU ni ΓÇ£latenciaΓÇ¥ sin una fuente fiable y compatible.
  - No usar├¡a barras o porcentajes de ΓÇ£boostΓÇ¥, ΓÇ£potenciaΓÇ¥ o rendimiento estimado.
  - No a├▒adir├¡a animaciones que simulen escaneo, limpieza o aceleraci├│n, ni acciones de sistema que parezcan ejecutarse.
  - No a├▒adir├¡a overlay, macros, keymap, crosshair ni funciones que interact├║en con Free Fire.
