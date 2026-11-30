package com.sielza.optimizer.android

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
import com.sielza.optimizer.android.core.detection.DeviceDetector
import com.sielza.optimizer.android.core.detection.DeviceSnapshot
import com.sielza.optimizer.android.core.profiles.PerformanceProfile
import com.sielza.optimizer.android.core.profiles.ProfileCatalog
import com.sielza.optimizer.android.core.rollback.ChangeRecord
import com.sielza.optimizer.android.core.rollback.RollbackStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val snapshot = DeviceDetector(this).detect()
        val rollbackStore = RollbackStore(this)
        val profiles = ProfileCatalog.profilesFor(
            deviceHasFreeFire = snapshot.freeFireInstalled,
            deviceHasFreeFireMax = snapshot.freeFireMaxInstalled,
        )
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SielzaHomeScreen(
                        snapshot = snapshot,
                        profiles = profiles,
                        rollbackStore = rollbackStore,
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
) {
    val scrollState = rememberScrollState()
    var history by remember { mutableStateOf(rollbackStore.history()) }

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
            text = "MVP en construcción",
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Android primero. Optimización real, medible y reversible.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Diagnóstico del dispositivo",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
        )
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
        InfoRow("Paquete Shizuku", if (snapshot.shizukuPackageInstalled) "Detectado" else "No detectado")
        InfoRow("Free Fire", if (snapshot.freeFireInstalled) "Instalado" else "No detectado")
        InfoRow("Free Fire Max", if (snapshot.freeFireMaxInstalled) "Instalado" else "No detectado")

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Perfiles detectados",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
        )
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
        Text(
            text = "Historial y restauración",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
        )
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
                    // Base de rollback: marca los registros como pendientes de restauración manual.
                    // Las acciones reales se implementarán cuando Shizuku y permisos estén listos.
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
            text = "Esta versión registra perfiles e historial. Todavía no aplica cambios reales al sistema.",
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
        )
    }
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
        Text("Reversible: ${if (profile.reversible) "sí" else "no"}", style = MaterialTheme.typography.bodySmall)
        Text("Cambios previstos:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
        profile.changes.forEach { change ->
            Text("• $change", style = MaterialTheme.typography.bodySmall)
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
