package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DGlyphFit
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.FixMyPhoneProblemItem
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppSecondaryColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DCoralStart
import kotlin.math.cos
import kotlin.math.sin

private const val ORBIT_DURATION_MS = 7000
private const val PULSE_DURATION_MS = 1100
private const val PROGRESS_DURATION_MS = 500
private const val START_ANGLE = -90f
private const val MIN_SWEEP = 6f

@Composable
fun FixMyPhoneScanner(
    item: FixMyPhoneProblemItem,
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(PROGRESS_DURATION_MS),
        label = "scanProgress",
    )
    val transition = rememberInfiniteTransition(label = "scanner")
    val orbitAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(ORBIT_DURATION_MS, easing = LinearEasing)),
        label = "orbit",
    )
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(PULSE_DURATION_MS), RepeatMode.Reverse),
        label = "pulse",
    )
    val trackColor = AppTheme.extendedColors.stroke
    val discColor = MaterialTheme.colorScheme.secondaryContainer

    Box(
        modifier = modifier.size(240.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawScannerRings(
                progress = animatedProgress,
                orbitAngle = orbitAngle,
                trackColor = trackColor,
                discColor = discColor,
            )
        }
        Icon3D(
            iconRes = item.glyph,
            palette = item.palette,
            size = 84.dp,
            glyphFit = Icon3DGlyphFit.FullFace,
            modifier = Modifier.graphicsLayer {
                scaleX = pulse
                scaleY = pulse
            },
        )
    }
}

private fun DrawScope.drawScannerRings(
    progress: Float,
    orbitAngle: Float,
    trackColor: Color,
    discColor: Color,
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val ringStroke = 12.dp.toPx()
    val ringRadius = size.minDimension / 2f - 18.dp.toPx()
    val arcTopLeft = Offset(center.x - ringRadius, center.y - ringRadius)
    val arcSize = Size(ringRadius * 2f, ringRadius * 2f)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(AppSecondaryColor.copy(alpha = 0.16f), Color.Transparent),
            center = center,
            radius = size.minDimension / 2f,
        ),
        radius = size.minDimension / 2f,
    )
    drawCircle(color = trackColor, radius = ringRadius, style = Stroke(width = ringStroke))
    drawArc(
        brush = Brush.linearGradient(listOf(AppMainColor, AppSecondaryColor)),
        startAngle = START_ANGLE,
        sweepAngle = (360f * progress).coerceAtLeast(MIN_SWEEP),
        useCenter = false,
        topLeft = arcTopLeft,
        size = arcSize,
        style = Stroke(width = ringStroke, cap = StrokeCap.Round),
    )

    val orbitRadius = ringRadius - 22.dp.toPx()
    rotate(orbitAngle, center) {
        drawCircle(
            color = AppSecondaryColor.copy(alpha = 0.3f),
            radius = orbitRadius,
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 7.dp.toPx())),
            ),
        )
        drawOrbitDot(center, orbitRadius, 200f, 4.dp.toPx(), AppMainColor.copy(alpha = 0.6f))
        drawOrbitDot(center, orbitRadius, 30f, 3.dp.toPx(), AppSecondaryColor.copy(alpha = 0.7f))
        drawOrbitDot(center, orbitRadius, 310f, 2.5.dp.toPx(), Icon3DCoralStart)
    }

    val discRadius = 62.dp.toPx()
    drawCircle(color = discColor, radius = discRadius)
    drawCircle(color = Color.White.copy(alpha = 0.6f), radius = discRadius, style = Stroke(2.dp.toPx()))
}

private fun DrawScope.drawOrbitDot(
    center: Offset,
    radius: Float,
    angleDegrees: Float,
    dotRadius: Float,
    color: Color,
) {
    val radians = Math.toRadians(angleDegrees.toDouble())
    drawCircle(
        color = color,
        radius = dotRadius,
        center = Offset(
            x = center.x + radius * cos(radians).toFloat(),
            y = center.y + radius * sin(radians).toFloat(),
        ),
    )
}
