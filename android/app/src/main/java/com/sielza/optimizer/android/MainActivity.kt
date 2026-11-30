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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sielza.optimizer.android.core.detection.DeviceDetector
import com.sielza.optimizer.android.core.detection.DeviceSnapshot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val snapshot = DeviceDetector(this).detect()
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SielzaHomeScreen(snapshot)
                }
            }
        }
    }
}

@Composable
private fun SielzaHomeScreen(snapshot: DeviceSnapshot) {
    val scrollState = rememberScrollState()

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

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Los valores de RAM y sensores pueden variar según el dispositivo. Esta pantalla no modifica el sistema.",
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.4f),
        )
    }
}
