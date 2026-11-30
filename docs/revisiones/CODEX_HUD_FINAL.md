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
