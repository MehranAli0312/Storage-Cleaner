package com.example.alldoccompose.ui.screens.wacleaner.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
internal fun StorageStatChip(
    color: Color,
    label: String,
    value: String,
    muted: Color,
    strong: Color,
    alignEnd: Boolean = false,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (!alignEnd) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color),
            )
            Spacer(Modifier.size(8.dp))
        }
        Column(horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = muted),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = strong,
                ),
            )
        }
        if (alignEnd) {
            Spacer(Modifier.size(8.dp))
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

@Composable
internal fun LuxuryLinearProgress(
    progress: Float,
    showEffects: Boolean,
    primary: Color,
    secondary: Color,
    trackColor: Color,
    shimmerPhase: Float,
    glowPulse: Float,
    ripplePhase: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val barHeight = 12.dp.toPx()
        val top = (size.height - barHeight) / 2f
        val radius = CornerRadius(barHeight / 2f, barHeight / 2f)
        val fillWidth = (size.width * progress.coerceIn(0f, 1f)).coerceAtLeast(
            if (progress > 0f) barHeight else 0f
        )

        drawRoundRect(
            brush = Brush.horizontalGradient(
                listOf(
                    primary.copy(alpha = 0.10f * glowPulse),
                    secondary.copy(alpha = 0.16f * glowPulse),
                    Color.Transparent,
                )
            ),
            topLeft = Offset(0f, top - 4.dp.toPx()),
            size = Size(size.width, barHeight + 8.dp.toPx()),
            cornerRadius = CornerRadius(barHeight, barHeight),
        )

        drawRoundRect(
            color = trackColor,
            topLeft = Offset(0f, top),
            size = Size(size.width, barHeight),
            cornerRadius = radius,
        )

        if (fillWidth <= 0f) return@Canvas

        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(primary, secondary, primary.copy(alpha = 0.9f)),
                startX = 0f,
                endX = fillWidth,
            ),
            topLeft = Offset(0f, top),
            size = Size(fillWidth, barHeight),
            cornerRadius = radius,
        )

        if (!showEffects) return@Canvas

        val shimmerCenter = fillWidth * shimmerPhase
        val shimmerHalf = fillWidth * 0.22f
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colorStops = arrayOf(
                    0f to Color.Transparent,
                    0.45f to Color.White.copy(alpha = 0.35f),
                    0.55f to Color.White.copy(alpha = 0.55f),
                    1f to Color.Transparent,
                ),
                startX = shimmerCenter - shimmerHalf,
                endX = shimmerCenter + shimmerHalf,
            ),
            topLeft = Offset(0f, top),
            size = Size(fillWidth, barHeight),
            cornerRadius = radius,
        )

        val tipX = fillWidth - barHeight / 2f
        val tipY = size.height / 2f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.55f * glowPulse),
                    secondary.copy(alpha = 0.4f * glowPulse),
                    Color.Transparent,
                ),
                center = Offset(tipX, tipY),
                radius = barHeight * 2.4f,
            ),
            radius = barHeight * 2.4f,
            center = Offset(tipX, tipY),
        )

        val rippleRadius = barHeight * (0.8f + ripplePhase * 1.8f)
        drawCircle(
            color = secondary.copy(alpha = (1f - ripplePhase) * 0.5f),
            radius = rippleRadius,
            center = Offset(tipX, tipY),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
        )
        val ripple2 = ((ripplePhase + 0.45f) % 1f)
        drawCircle(
            color = primary.copy(alpha = (1f - ripple2) * 0.35f),
            radius = barHeight * (0.8f + ripple2 * 1.8f),
            center = Offset(tipX, tipY),
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round),
        )

        drawCircle(
            color = Color.White.copy(alpha = 0.95f),
            radius = barHeight * 0.32f,
            center = Offset(tipX, tipY),
        )
        drawCircle(
            color = primary,
            radius = barHeight * 0.16f,
            center = Offset(tipX, tipY),
        )
    }
}
