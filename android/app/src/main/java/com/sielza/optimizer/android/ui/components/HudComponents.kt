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

/** Pestañas de la app. */
enum class HudTab(val label: String) {
    INICIO("Inicio"),
    MONITOR("Monitor"),
    JUEGOS("Juegos"),
    HISTORIAL("Historial"),
}

/**
 * Fondo HUD: gradiente oscuro, dos brillos suaves y rejilla estática.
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

/** Tarjeta base del HUD: fondo oscuro, borde neón tenue y esquinas redondeadas. */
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

/** Botón principal con gradiente cyan→violeta. */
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

/** Botón secundario con borde neón. */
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

/** Encabezado de sección con barra de acento vertical. */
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

/** Métrica compacta (batería / temperatura) en una tarjeta pequeña. */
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

/** Tarjeta-resumen que además navega a otra pestaña. */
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
            Text(text = "›", style = MaterialTheme.typography.titleLarge, color = accent)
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

/** Fila etiqueta → valor con valor monoespaciado. */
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

/** Barra de navegación inferior. */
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

/** Íconos de línea dibujados a mano (sin dependencias extra). */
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
