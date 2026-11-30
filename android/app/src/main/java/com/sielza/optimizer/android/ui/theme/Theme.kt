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
