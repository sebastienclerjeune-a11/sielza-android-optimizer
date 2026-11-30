package com.sielza.optimizer.android.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Acento de advertencia del HUD (estado experimental o métrica en riesgo). */
val SielzaWarning = Color(0xFFFFB020)

/** Acento de éxito, alineado con `tertiary`. */
val SielzaSuccess = Color(0xFFB6FF3B)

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
