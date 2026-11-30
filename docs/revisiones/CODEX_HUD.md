codex : OpenAI Codex v0.171.0-alpha.13.2
At line:1 char:57
+ ... \_prompt_codex_hud.md | codex exec --sandbox read-only - 2>&1 | Out-F ...
+                             ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    + CategoryInfo          : NotSpecified: (OpenAI Codex v0.171.0-alpha.13.2:String) [], RemoteException
    + FullyQualifiedErrorId : NativeCommandError
 
--------
workdir: C:\Users\Sebastian\Documents\Default Project\sielza-android-optimizer
model: gpt-6-luna
provider: openai
approval: never
sandbox: read-only
reasoning effort: none
reasoning summaries: none
session id: 01a22ddc-e80b-7841-a4e1-10eac2e7f889
--------
user
Eres un ingeniero Android experto en Jetpack Compose. Trabajas en el repo de "Sielza Android Optimizer" (cwd actual).

REGLAS DEL PROYECTO (obligatorias):
- Kotlin + Compose + Material3, minSdk 24, compileSdk 35.
- Prohibido: root, modificar Free Fire, DLLs, texturas, macros, keymap, ret??cula, prometer 120/144 FPS, placebos, 
permiso INTERNET.
- La app tiene gama LOW/MID/HIGH y MotionLevel (REDUCED/NORMAL/FULL) en `domain/PerformanceTier.kt`. En gama baja se 
reducen efectos propios.

TAREA (no modifiques archivos; solo prop??n):
1. Lee `android/app/src/main/java/com/sielza/optimizer/android/MainActivity.kt`, `ui/theme/Theme.kt` y 
`domain/PerformanceTier.kt`.
2. Prop??n el c??digo Kotlin/Compose real y compilable de DOS componentes reutilizables:
   a) `MetricGauge`: arco dibujado en Canvas, muestra un valor 0..1, etiqueta y valor num??rico, color seg??n estado. 
Si `motionLevel == REDUCED`, sin animaci??n (valor directo); si no, animaci??n corta con `animateFloatAsState` 
(150-250 ms).
   b) `StatusChip`: chip con texto y estado (AVAILABLE / EXPERIMENTAL / BLOCKED / UNKNOWN) con colores del tema.
3. Indica exactamente qu?? imports necesitan y en qu?? paquete deber??an vivir (sugerencia: `ui/components/`).
4. Se??ala 3 riesgos concretos de rendimiento en gama baja y c??mo los evitas.

Devuelve SOLO markdown en ESPA??OL con los bloques de c??digo completos. M??ximo ~700 palabras de texto adem??s del 
c??digo.


codex
Voy a revisar esos tres archivos para ajustar los componentes a los paquetes, tema y tipos reales del proyecto; no 
har├⌐ cambios.
exec
"C:\\Windows\\System32\\WindowsPowerShell\\v1.0\\powershell.exe" -Command 'Get-Content 
android/app/src/main/java/com/sielza/optimizer/android/MainActivity.kt; Get-Content 
android/app/src/main/java/com/sielza/optimizer/android/ui/theme/Theme.kt; Get-Content 
android/app/src/main/java/com/sielza/optimizer/android/domain/PerformanceTier.kt' in 
C:\Users\Sebastian\Documents\Default Project\sielza-android-optimizer
 succeeded in 525ms:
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
import com.sielza.optimizer.android.domain.HealthMetrics
import com.sielza.optimizer.android.domain.MetricDelta
import com.sielza.optimizer.android.domain.MotionLevel
import com.sielza.optimizer.android.domain.PerformanceTier
import com.sielza.optimizer.android.domain.ProfilePlanner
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
            .padding(24.dp),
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
            text = "MVP en construcciA3n",
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Android primero. OptimizaciA3n real, medible y reversible.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(24.dp))
        SectionTitle("DiagnA3stico del dispositivo")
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
        InfoRow("ResoluciA3n", "${snapshot.displayWidthPx} x ${snapshot.displayHeightPx} px")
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
            "BaterA-a",
            buildString {
                append(health.batteryPercent?.let { "$it%" } ?: "No disponible")
                if (health.batteryCharging) append(" (cargando)")
            },
        )
        InfoRow(
            "Temperatura baterA-a",
            health.batteryTemperatureC?.let { String.format(Locale.getDefault(), "%.1f A∩┐╜C", it) }
                ?: "No disponible",
        )
        InfoRow("Estado tAcrmico", health.thermalLabel)
        InfoRow(
            "Margen tAcrmico",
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
                Text("Iniciar mediciA3n")
            }
        }
        sessionStart?.let { start ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "MediciA3n en curso desde ${start.timestamp}",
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
                Text("Cerrar mediciA3n")
            }
        }
        if (comparison.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Comparativa antes/despuAcs",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
            )
            comparison.forEach { delta ->
                Text(
                    text = "${delta.name}: ${String.format(Locale.getDefault(), "%.1f", delta.before)} ∩┐╜+' " +
                        "${String.format(Locale.getDefault(), "%.1f", delta.after)} ${delta.unit} " +
                        "(${if (delta.notable) "cambio relevante" else "sin cambio detectable"})",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (!HealthComparison.hasNotableChange(comparison)) {
                Text(
                    text = "Sin cambio detectable en las mActricas medidas.",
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
            val status = when (availability) {
                is Availability.Available -> "disponible"
                is Availability.Unavailable -> availability.reason
            }
            Text(
                text = "∩┐╜?∩┐╜ ${capabilityLabel(capability)}: $status",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Plan de acciones (vista previa, nada se aplica)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = "Incluidas: ${if (plan.isEmpty) "ninguna" else plan.included.joinToString { it.name }}",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth(),
        )
        if (plan.skipped.isNotEmpty()) {
            Text("Omitidas:", style = MaterialTheme.typography.bodySmall, modifier = Modifier.fillMaxWidth())
            plan.skipped.forEach { skipped ->
                Text(
                    text = "∩┐╜?∩┐╜ ${skipped.action.name}: ${skipped.reason}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        SectionTitle("Modo de interfaz")
        Text(
            text = "Gama detectada: ${tierLabel(tierDecision.tier)} A∩┐╜ Animaciones: 
${motionLabel(tierDecision.motionLevel)}",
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
        Text(
            text = "Son recomendaciones para que las cambies tA∩┐╜. La app no modifica Free Fire ni sus archivos.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(8.dp))
        gameRecommendations.forEach { recommendation ->
            Text(
                text = "∩┐╜?∩┐╜ ${recommendation.setting}: ${recommendation.value}",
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
                text = "No se detectA3 Free Fire ni Free Fire Max. Los perfiles aparecerA∩┐╜n cuando el juego estAc 
instalado.",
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
                            status = "REGISTRADO - SIN CAMBIOS REALES AAsN",
                        )
                        rollbackStore.save(record)
                        history = rollbackStore.history()
                    },
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        SectionTitle("Historial y restauraciA3n")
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
                            last.copy(status = "PENDIENTE DE RESTAURACIA"N MANUAL")
                        )
                        history = rollbackStore.history()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Marcar A∩┐╜ltimo cambio para restaurar")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Esta versiA3n no aplica cambios reales al sistema. El monitor solo mide; los perfiles solo 
registran.",
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
        )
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

private fun capabilityLabel(capability: Capability): String = when (capability) {
    Capability.MONITOR_SALUD -> "Monitor de salud"
    Capability.DND -> "Modo no disturbar"
    Capability.ANIMACIONES_SISTEMA -> "Animaciones del sistema"
    Capability.REFRESH_RATE -> "Tasa de refresco"
    Capability.RESOLUCION_PANTALLA -> "ResoluciA3n de pantalla (experimental)"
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
        Text("Requiere Shizuku: ${if (profile.requiresShizuku) "sA-" else "no"}", style = 
MaterialTheme.typography.bodySmall)
        Text("Reversible: ${if (profile.reversible) "sA-" else "no"}", style = MaterialTheme.typography.bodySmall)
        Text("Cambios previstos:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
        profile.changes.forEach { change ->
            Text("∩┐╜?∩┐╜ $change", style = MaterialTheme.typography.bodySmall)
        }
        Button(onClick = onApply, modifier = Modifier.fillMaxWidth()) {
            Text("Registrar perfil")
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
package com.sielza.optimizer.android.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SielzaColors = darkColorScheme(
    primary = Color(0xFF00E5FF),
    onPrimary = Color(0xFF001418),
    secondary = Color(0xFF7C4DFF),
    onSecondary = Color(0xFFF4EEFF),
    tertiary = Color(0xFFB6FF3B),
    background = Color(0xFF05070F),
    onBackground = Color(0xFFE6F1FF),
    surface = Color(0xFF0B1020),
    onSurface = Color(0xFFE6F1FF),
    surfaceVariant = Color(0xFF121A30),
    onSurfaceVariant = Color(0xFF8FA3BF),
    error = Color(0xFFFF4D6D),
    onError = Color(0xFF2A0008),
)

@Composable
fun SielzaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SielzaColors,
        content = content,
    )
}
package com.sielza.optimizer.android.domain

enum class PerformanceTier { LOW, MID, HIGH }

enum class MotionLevel { REDUCED, NORMAL, FULL }

data class TierDecision(
    val tier: PerformanceTier,
    val motionLevel: MotionLevel,
    val reason: String,
)

/**
 * ClasificaciA3n por capacidades detectadas, no por marca/modelo.
 * La app usa esto para bajar sus propios efectos en gama baja; nunca para
 * cambiar ajustes del juego ni del sistema.
 */
object DeviceTierEvaluator {

    private const val LOW_RAM_MB = 3_072L
    private const val MID_RAM_MB = 5_120L
    private const val MIN_COMFORTABLE_API = 26

    fun evaluate(totalMemoryMb: Long, apiLevel: Int): TierDecision = when {
        totalMemoryMb <= LOW_RAM_MB || apiLevel < MIN_COMFORTABLE_API -> TierDecision(
            tier = PerformanceTier.LOW,
            motionLevel = MotionLevel.REDUCED,
            reason = "RAM detectada ${totalMemoryMb} MB o Android API $apiLevel. " +
                "Se reducen animaciones y efectos para no cargar el telAcfono.",
        )
        totalMemoryMb <= MID_RAM_MB -> TierDecision(
            tier = PerformanceTier.MID,
            motionLevel = MotionLevel.NORMAL,
            reason = "RAM detectada ${totalMemoryMb} MB. " +
                "Animaciones normales y sin efectos pesados.",
        )
        else -> TierDecision(
            tier = PerformanceTier.HIGH,
            motionLevel = MotionLevel.FULL,
            reason = "RAM detectada ${totalMemoryMb} MB. " +
                "Se pueden usar animaciones completas, siempre midiendo el consumo.",
        )
    }
}

codex
## Ubicaci├│n

Sugiero `android/app/src/main/java/com/sielza/optimizer/android/ui/components/MetricGauge.kt` y `StatusChip.kt`, ambos 
en el paquete `com.sielza.optimizer.android.ui.components`.

`MainActivity.kt` ya importa `MotionLevel`; el nivel de movimiento puede pasarse a `MetricGauge` desde 
`tierDecision.motionLevel`. `Theme.kt` define colores Material3 para `primary`, `secondary`, `tertiary`, `error` y 
`surfaceVariant`, que uso para los estados.

## `MetricGauge.kt`

```kotlin
package com.sielza.optimizer.android.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.sielza.optimizer.android.domain.MotionLevel
import java.util.Locale

enum class GaugeStatus {
    AVAILABLE, EXPERIMENTAL, BLOCKED, UNKNOWN
}

@Composable
fun MetricGauge(
    value: Float,
    label: String,
    motionLevel: MotionLevel,
    status: GaugeStatus,
    modifier: Modifier = Modifier,
) {
    val target = value.coerceIn(0f, 1f)
    val animated = animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 200),
        label = "metric-gauge",
    ).value
    val progress = if (motionLevel == MotionLevel.REDUCED) target else animated

    val scheme = MaterialTheme.colorScheme
    val color = when (status) {
        GaugeStatus.AVAILABLE -> scheme.primary
        GaugeStatus.EXPERIMENTAL -> scheme.tertiary
        GaugeStatus.BLOCKED -> scheme.error
        GaugeStatus.UNKNOWN -> scheme.onSurfaceVariant
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(modifier = Modifier.size(88.dp)) {
            val inset = 6.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = scheme.surfaceVariant,
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
            )
            drawArc(
                color = color,
                startAngle = 150f,
                sweepAngle = 240f * progress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        Text(text = label, style = MaterialTheme.typography.labelMedium)
        Text(
            text = String.format(Locale.getDefault(), "%.0f%%", target * 100f),
            style = MaterialTheme.typography.titleMedium,
            color = color,
        )
    }
}
```

Con `REDUCED`, el arco usa directamente el valor objetivo. En otros niveles, sigue la animaci├│n de 200 ms. El n├║mero 
muestra el valor actual de entrada, sin animarlo.

## `StatusChip.kt`

```kotlin
package com.sielza.optimizer.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class StatusState {
    AVAILABLE, EXPERIMENTAL, BLOCKED, UNKNOWN
}

@Composable
fun StatusChip(
    text: String,
    status: StatusState,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val (background, foreground) = when (status) {
        StatusState.AVAILABLE -> scheme.primary.copy(alpha = 0.16f) to scheme.primary
        StatusState.EXPERIMENTAL -> scheme.tertiary.copy(alpha = 0.16f) to scheme.tertiary
        StatusState.BLOCKED -> scheme.error.copy(alpha = 0.16f) to scheme.error
        StatusState.UNKNOWN -> scheme.surfaceVariant to scheme.onSurfaceVariant
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text = text,
            color = foreground,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
```

## Imports y rendimiento

Los imports completos est├ín incluidos en cada archivo. Para usarlos desde otro paquete, importa `MetricGauge`, 
`GaugeStatus`, `StatusChip` y `StatusState` desde `com.sielza.optimizer.android.ui.components`.

Riesgos concretos en gama baja y mitigaciones:

1. **Redibujar el arco en cada fotograma de animaci├│n:** mantener una duraci├│n corta y saltarse la animaci├│n con 
`MotionLevel.REDUCED`.
2. **Canvas grande o muchos gauges simult├íneos:** el componente usa un lienzo fijo de 88 dp; limitar cu├íntos se 
muestran en una pantalla.
3. **Recomposiciones frecuentes por valores que cambian continuamente:** actualizar la m├⌐trica solo cuando haya una 
lectura nueva y necesaria, no mediante sondeo r├ípido.
tokens used
17,969
## Ubicaci├│n

Sugiero `android/app/src/main/java/com/sielza/optimizer/android/ui/components/MetricGauge.kt` y `StatusChip.kt`, ambos en el paquete `com.sielza.optimizer.android.ui.components`.

`MainActivity.kt` ya importa `MotionLevel`; el nivel de movimiento puede pasarse a `MetricGauge` desde `tierDecision.motionLevel`. `Theme.kt` define colores Material3 para `primary`, `secondary`, `tertiary`, `error` y `surfaceVariant`, que uso para los estados.

## `MetricGauge.kt`

```kotlin
package com.sielza.optimizer.android.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.sielza.optimizer.android.domain.MotionLevel
import java.util.Locale

enum class GaugeStatus {
    AVAILABLE, EXPERIMENTAL, BLOCKED, UNKNOWN
}

@Composable
fun MetricGauge(
    value: Float,
    label: String,
    motionLevel: MotionLevel,
    status: GaugeStatus,
    modifier: Modifier = Modifier,
) {
    val target = value.coerceIn(0f, 1f)
    val animated = animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 200),
        label = "metric-gauge",
    ).value
    val progress = if (motionLevel == MotionLevel.REDUCED) target else animated

    val scheme = MaterialTheme.colorScheme
    val color = when (status) {
        GaugeStatus.AVAILABLE -> scheme.primary
        GaugeStatus.EXPERIMENTAL -> scheme.tertiary
        GaugeStatus.BLOCKED -> scheme.error
        GaugeStatus.UNKNOWN -> scheme.onSurfaceVariant
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(modifier = Modifier.size(88.dp)) {
            val inset = 6.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = scheme.surfaceVariant,
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
            )
            drawArc(
                color = color,
                startAngle = 150f,
                sweepAngle = 240f * progress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        Text(text = label, style = MaterialTheme.typography.labelMedium)
        Text(
            text = String.format(Locale.getDefault(), "%.0f%%", target * 100f),
            style = MaterialTheme.typography.titleMedium,
            color = color,
        )
    }
}
```

Con `REDUCED`, el arco usa directamente el valor objetivo. En otros niveles, sigue la animaci├│n de 200 ms. El n├║mero muestra el valor actual de entrada, sin animarlo.

## `StatusChip.kt`

```kotlin
package com.sielza.optimizer.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class StatusState {
    AVAILABLE, EXPERIMENTAL, BLOCKED, UNKNOWN
}

@Composable
fun StatusChip(
    text: String,
    status: StatusState,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val (background, foreground) = when (status) {
        StatusState.AVAILABLE -> scheme.primary.copy(alpha = 0.16f) to scheme.primary
        StatusState.EXPERIMENTAL -> scheme.tertiary.copy(alpha = 0.16f) to scheme.tertiary
        StatusState.BLOCKED -> scheme.error.copy(alpha = 0.16f) to scheme.error
        StatusState.UNKNOWN -> scheme.surfaceVariant to scheme.onSurfaceVariant
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text = text,
            color = foreground,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
```

## Imports y rendimiento

Los imports completos est├ín incluidos en cada archivo. Para usarlos desde otro paquete, importa `MetricGauge`, `GaugeStatus`, `StatusChip` y `StatusState` desde `com.sielza.optimizer.android.ui.components`.

Riesgos concretos en gama baja y mitigaciones:

1. **Redibujar el arco en cada fotograma de animaci├│n:** mantener una duraci├│n corta y saltarse la animaci├│n con `MotionLevel.REDUCED`.
2. **Canvas grande o muchos gauges simult├íneos:** el componente usa un lienzo fijo de 88 dp; limitar cu├íntos se muestran en una pantalla.
3. **Recomposiciones frecuentes por valores que cambian continuamente:** actualizar la m├⌐trica solo cuando haya una lectura nueva y necesaria, no mediante sondeo r├ípido.
