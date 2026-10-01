package com.phone.cleaner.junk.remover.storage.boost.ui.screens.adbreak.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.BrandGradient
import java.util.Locale

private val HaloSize = 232.dp
private val DiscSize = 184.dp
private val DiscElevation = 12.dp
private val RingStrokeWidth = 8.dp
private val CountdownNumberSize = 64.sp
private const val RING_START_ANGLE = -90f
private const val FULL_SWEEP_ANGLE = 360f
private const val NUMBER_ENTER_SCALE = 0.8f

@Composable
fun AdCountdownRing(
    progress: () -> Float,
    secondsLeft: Int,
    modifier: Modifier = Modifier,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val trackColor = AppTheme.extendedColors.stroke
    val progressBrush = remember(isRtl) {
        val colors = if (isRtl) BrandGradient.colors.reversed() else BrandGradient.colors
        Brush.horizontalGradient(colors)
    }
    val sweepDirection = if (isRtl) -1f else 1f

    Box(
        modifier = modifier
            .size(HaloSize)
            .background(AppTheme.extendedColors.countdownHalo, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(DiscSize)
                .shadow(
                    elevation = DiscElevation,
                    shape = CircleShape,
                    ambientColor = MaterialTheme.colorScheme.primary,
                    spotColor = MaterialTheme.colorScheme.primary,
                )
                .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
                .drawBehind {
                    val strokeWidth = RingStrokeWidth.toPx()
                    val arcTopLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    drawArc(
                        color = trackColor,
                        startAngle = RING_START_ANGLE,
                        sweepAngle = FULL_SWEEP_ANGLE,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth),
                    )
                    drawArc(
                        brush = progressBrush,
                        startAngle = RING_START_ANGLE,
                        sweepAngle = FULL_SWEEP_ANGLE * progress() * sweepDirection,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = secondsLeft,
                transitionSpec = {
                    (fadeIn() + scaleIn(initialScale = NUMBER_ENTER_SCALE)) togetherWith fadeOut()
                },
                label = "adCountdownNumber",
            ) { seconds ->
                Text(
                    text = String.format(Locale.getDefault(), "%d", seconds),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = CountdownNumberSize,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
    }
}
