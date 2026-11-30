package com.sielza.optimizer.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.sielza.optimizer.android.ui.theme.SielzaWarning

enum class StatusState { AVAILABLE, EXPERIMENTAL, BLOCKED, UNKNOWN }

/**
 * Chip de estado del HUD. Solo comunica; no habilita ni bloquea nada por sí mismo.
 */
@Composable
fun StatusChip(
    text: String,
    status: StatusState,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val (background, foreground) = when (status) {
        StatusState.AVAILABLE -> scheme.primary.copy(alpha = 0.16f) to scheme.primary
        StatusState.EXPERIMENTAL -> SielzaWarning.copy(alpha = 0.16f) to SielzaWarning
        StatusState.BLOCKED -> scheme.error.copy(alpha = 0.16f) to scheme.error
        StatusState.UNKNOWN -> scheme.surfaceVariant to scheme.onSurfaceVariant
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(foreground),
        )
        Text(
            text = text,
            color = foreground,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(start = 6.dp),
        )
    }
}
