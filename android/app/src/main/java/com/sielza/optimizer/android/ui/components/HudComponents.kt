package com.sielza.optimizer.android.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin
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
    LAB("Lab"),
    HISTORIAL("Historial"),
}

/** Subsecciones del Laboratorio. Se navega con chips para no llenar la barra inferior. */
enum class LabSection(val label: String) {
    RESOLUCION("Resolución"),
    DISPLAY("Display"),
    KERNEL("Kernel"),
    APPS("Apps"),
    LIGERO("Ligero"),
    BREVENT("Brevent"),
    SHIZUKU("Shizuku"),
}

/** Selector horizontal ligero; solo muestra estado, no ejecuta operaciones. */
@Composable
fun LabSectionSelector(
    selected: LabSection,
    onSelect: (LabSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LabSection.entries.forEach { section ->
            ModePill(
                text = section.label,
                selected = section == selected,
                onClick = { onSelect(section) },
            )
        }
    }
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

/**
 * Botón principal grande del HUD, con halo detrás.
 * La etiqueta siempre describe algo que la app hace de verdad; no existe "BOOST".
 */
@Composable
fun PrimaryCta(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val shape = RoundedCornerShape(18.dp)
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 5.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            SielzaPrimary.copy(alpha = 0.22f),
                            SielzaSecondary.copy(alpha = 0.22f),
                        ),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Brush.horizontalGradient(listOf(SielzaPrimary, SielzaSecondary)))
                .clickable(onClick = onClick)
                .padding(vertical = 14.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = text,
                color = Color(0xFF041014),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp,
                textAlign = TextAlign.Center,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = Color(0xCC041014),
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                )
            }
        }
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

/**
 * Anillo grande central del HUD.
 * `centerValue` debe ser una cifra real; `centerLabel` dice qué es; el subvalor
 * añade contexto (por ejemplo "1,8 / 3,0 GB") para que el arco no parezca una nota.
 */
@Composable
fun HeroRing(
    fraction: Float,
    centerValue: String,
    centerLabel: String,
    tone: Color,
    motionLevel: MotionLevel,
    modifier: Modifier = Modifier,
    centerSubLabel: String? = null,
    ringSize: Int = 184,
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
            val inset = stroke / 2f + 10.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)
            val radius = arcSize.width / 2f
            val cx = size.width / 2f
            val cy = size.height / 2f
            val center = Offset(cx, cy)

            // Marcas del riel: cada 9° de los 270° útiles. Solo decorativas.
            val tickCount = 30
            for (i in 0..tickCount) {
                val angle = Math.toRadians((135.0 + 270.0 * i / tickCount))
                val major = i % 5 == 0
                val outer = radius + stroke / 2f + 2.dp.toPx()
                val inner = outer - (if (major) 7.dp.toPx() else 4.dp.toPx())
                drawLine(
                    color = Color.White.copy(alpha = if (major) 0.20f else 0.09f),
                    start = Offset(cx + cos(angle).toFloat() * inner, cy + sin(angle).toFloat() * inner),
                    end = Offset(cx + cos(angle).toFloat() * outer, cy + sin(angle).toFloat() * outer),
                    strokeWidth = if (major) 1.6f else 1f,
                )
            }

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
                    color = tone.copy(alpha = 0.20f),
                    startAngle = 135f,
                    sweepAngle = 270f * progress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke + 9.dp.toPx(), cap = StrokeCap.Round),
                )
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(SielzaPrimary, SielzaSecondary, SielzaPrimary),
                        center = center,
                    ),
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
                color = SielzaText,
            )
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.labelMedium,
                color = SielzaMuted,
            )
            if (centerSubLabel != null) {
                Text(
                    text = centerSubLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = SielzaPrimary,
                )
            }
        }
    }
}

/**
 * Métrica compacta (batería / temperatura / almacenamiento) en una tarjeta pequeña.
 * Si se pasa `fraction`, dibuja una microbarra de nivel real.
 */
@Composable
fun MiniMetric(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    fraction: Float? = null,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(SielzaSurfaceHigh)
            .border(1.dp, accent.copy(alpha = 0.28f), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = SielzaMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = accent,
        )
        if (fraction != null) {
            val filled = fraction.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0f
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(SielzaSurface),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(filled)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(accent),
                )
            }
        }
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
    badge: String = "ABRIR",
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(SielzaSurface, SielzaSurfaceHigh)))
            .border(1.dp, accent.copy(alpha = 0.2f), shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = title, style = MaterialTheme.typography.labelMedium, color = SielzaMuted)
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accent,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(accent.copy(alpha = 0.14f))
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            )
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

/** Píldora seleccionable para elegir modo de perfil. */
@Composable
fun ModePill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(50)
    val fill = if (selected) SielzaPrimary.copy(alpha = 0.18f) else Color.Transparent
    val border = if (selected) SielzaPrimary.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.12f)
    val tint = if (selected) SielzaPrimary else SielzaMuted
    Box(
        modifier = modifier
            .clip(shape)
            .background(fill)
            .border(1.dp, border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = tint,
            textAlign = TextAlign.Center,
        )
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
                        .background(if (active) SielzaSurfaceHigh.copy(alpha = 0.9f) else Color.Transparent)
                        .clickable { onSelect(tab) }
                        .padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .width(if (active) 18.dp else 0.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (active) {
                                    Brush.horizontalGradient(listOf(SielzaPrimary, SielzaSecondary))
                                } else {
                                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                },
                            ),
                    )
                    Spacer(modifier = Modifier.height(if (active) 4.dp else 7.dp))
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
            HudTab.LAB -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(s * 0.16f, s * 0.16f),
                    size = Size(s * 0.68f, s * 0.68f),
                    cornerRadius = CornerRadius(s * 0.14f),
                    style = stroke,
                )
                drawLine(tint, Offset(s * 0.5f, s * 0.16f), Offset(s * 0.5f, s * 0.84f), w, cap = StrokeCap.Round)
                drawLine(tint, Offset(s * 0.16f, s * 0.5f), Offset(s * 0.84f, s * 0.5f), w, cap = StrokeCap.Round)
                drawCircle(color = tint, radius = s * 0.12f, center = Offset(s * 0.5f, s * 0.5f), style = stroke)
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

/** Icono de refrescar dibujado a mano (el glifo "↻" no existe en todas las fuentes). */
@Composable
fun RefreshIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(18.dp)) {
        val s = size.minDimension
        val w = 2.dp.toPx()
        val stroke = Stroke(width = w, cap = StrokeCap.Round)
        val radius = s * 0.33f
        val center = Offset(s / 2f, s / 2f)
        val endAngle = Math.toRadians(-30.0)

        drawArc(
            color = tint,
            startAngle = 30f,
            sweepAngle = 300f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
            style = stroke,
        )

        val ex = center.x + radius * cos(endAngle).toFloat()
        val ey = center.y + radius * sin(endAngle).toFloat()
        val tangentX = -sin(endAngle).toFloat()
        val tangentY = cos(endAngle).toFloat()
        val len = s * 0.17f
        drawLine(
            color = tint,
            start = Offset(ex, ey),
            end = Offset(ex - tangentX * len + tangentY * len * 0.85f, ey - tangentY * len - tangentX * len * 0.85f),
            strokeWidth = w,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(ex, ey),
            end = Offset(ex - tangentX * len - tangentY * len * 0.85f, ey - tangentY * len + tangentX * len * 0.85f),
            strokeWidth = w,
            cap = StrokeCap.Round,
        )
    }
}

/** Texto grande de porcentaje para el anillo (helper reutilizable). */
fun fractionToPercent(fraction: Float): String = "${(fraction * 100f).roundToInt()}%"
