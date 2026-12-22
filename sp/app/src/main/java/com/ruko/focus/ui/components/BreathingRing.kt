package com.ruko.focus.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Calm Apple Watch Mindfulness-style breathing ring with crisp countdown progress arc.
 */
@Composable
fun BreathingRing(
    remainingSeconds: Int,
    totalSeconds: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 176.dp,
    label: String? = null
) {
    val infiniteTransition = rememberInfiniteTransition(label = "breathing")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val progress = if (totalSeconds > 0) {
        (1f - remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    } else 1f

    val breatheCue = when {
        remainingSeconds <= 0 -> "Ready"
        pulse > 0.97f -> "Saans andar..."
        else -> "Saans bahar..."
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = 10.dp.toPx()
            val radius = (this.size.minDimension - strokePx) / 2f

            // Soft glowing breathing aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.24f),
                        accentColor.copy(alpha = 0.04f),
                        Color.Transparent
                    ),
                    radius = radius * pulse
                ),
                radius = radius * pulse
            )

            // Hairline track circle
            drawCircle(
                color = accentColor.copy(alpha = 0.16f),
                radius = radius,
                style = Stroke(width = strokePx)
            )

            // Progress sweep arc
            drawArc(
                color = accentColor,
                startAngle = -90f,
                sweepAngle = progress * 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (remainingSeconds > 0) "${remainingSeconds}s" else "✓",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = label ?: breatheCue,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
