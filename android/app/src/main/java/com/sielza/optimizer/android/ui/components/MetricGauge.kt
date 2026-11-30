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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sielza.optimizer.android.domain.GaugeTone
import com.sielza.optimizer.android.domain.MotionLevel
import com.sielza.optimizer.android.ui.theme.SielzaWarning

/**
 * Arco de métrica del HUD. Animación corta (200 ms) y solo si el nivel de
 * movimiento no es REDUCED; en gama baja dibuja el valor directo.
 */
@Composable
fun MetricGauge(
    fraction: Float,
    label: String,
    displayValue: String,
    tone: GaugeTone,
    motionLevel: MotionLevel,
    modifier: Modifier = Modifier,
) {
    val target = fraction.coerceIn(0f, 1f)
    // En gama baja no se crea la animación: no solo se ignora su salida.
    val progress = if (motionLevel == MotionLevel.REDUCED) {
        target
    } else {
        animateFloatAsState(
            targetValue = target,
            animationSpec = tween(durationMillis = 200),
            label = "metric-gauge",
        ).value
    }

    val scheme = MaterialTheme.colorScheme
    val color = when (tone) {
        GaugeTone.OK -> scheme.primary
        GaugeTone.WARN -> SielzaWarning
        GaugeTone.DANGER -> scheme.error
        GaugeTone.NEUTRAL -> scheme.onSurfaceVariant
    }

    Column(
        modifier = modifier.semantics { contentDescription = "$label: $displayValue" },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(modifier = Modifier.size(84.dp)) {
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
            if (progress > 0f) {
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
        }
        Text(text = label, style = MaterialTheme.typography.labelMedium)
        Text(
            text = displayValue,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = color,
        )
    }
}
