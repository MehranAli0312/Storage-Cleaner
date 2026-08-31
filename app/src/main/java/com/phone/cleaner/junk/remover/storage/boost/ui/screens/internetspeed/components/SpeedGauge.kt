package com.phone.cleaner.junk.remover.storage.boost.ui.screens.internetspeed.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.internetspeed.data.SPEED_GAUGE_START_ANGLE
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.internetspeed.data.SPEED_GAUGE_SWEEP
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.internetspeed.data.gaugeAngleAt
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.internetspeed.data.speedGaugeArcHead
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.internetspeed.data.speedGaugeArcTail
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.internetspeed.data.speedGaugeInnerRing
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.internetspeed.data.speedGaugeLabelColor
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.internetspeed.data.speedGaugeLabels
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.internetspeed.data.speedToGaugeFraction
import kotlin.math.cos
import kotlin.math.sin

/** Number of slices the progress arc is drawn in; enough that the taper reads as smooth. */
private const val ARC_SEGMENTS = 220

@Composable
fun SpeedGauge(
    speedMbps: Float,
    modifier: Modifier = Modifier,
) {
    val animatedSpeed by animateFloatAsState(
        targetValue = speedMbps,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "speedGauge",
    )

    val density = LocalDensity.current
    val labelTextSizePx = with(density) { 13.sp.toPx() }
    val labelArgb = speedGaugeLabelColor.toArgb()

    // Hoisted: allocating a Paint per label on every frame would churn the draw pass.
    val labelPaint = remember(labelArgb, labelTextSizePx) {
        android.graphics.Paint().apply {
            color = labelArgb
            textSize = labelTextSizePx
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxArcStroke = 26.dp.toPx()
            val outerRadius = size.minDimension / 2f - maxArcStroke / 2f
            val progress = speedToGaugeFraction(animatedSpeed)

            drawTaperedArc(
                center = center,
                outerRadius = outerRadius,
                progress = progress,
                maxStroke = maxArcStroke,
            )

            val labelRadius = outerRadius - maxArcStroke
            drawGaugeLabels(
                center = center,
                labelRadius = labelRadius,
                paint = labelPaint,
                baselineShift = labelTextSizePx / 3f,
            )

            // Soft inner ring the needle sweeps inside.
            val ringRadius = labelRadius - 22.dp.toPx()
            drawCircle(
                color = speedGaugeInnerRing,
                radius = ringRadius,
                center = center,
                style = Stroke(width = 6.dp.toPx()),
            )

            drawNeedle(
                center = center,
                length = ringRadius + 16.dp.toPx(),
                angleDegrees = gaugeAngleAt(progress),
                baseHalfWidth = 7.dp.toPx(),
            )

            drawHub(center = center, radius = 15.dp.toPx())
        }
    }
}

/**
 * Progress arc that starts as a hairline at the tail and thickens towards the head, matching the
 * comet-like sweep in the design. Compose has no variable-width stroke, so the arc is walked in
 * short segments whose width, radius and colour are interpolated.
 */
private fun DrawScope.drawTaperedArc(
    center: Offset,
    outerRadius: Float,
    progress: Float,
    maxStroke: Float,
) {
    if (progress <= 0f) return

    val minStroke = 1.5.dp.toPx()
    val tailRadius = outerRadius - maxStroke * 0.55f
    val sweptDegrees = SPEED_GAUGE_SWEEP * progress
    val segmentDegrees = sweptDegrees / ARC_SEGMENTS

    for (index in 0 until ARC_SEGMENTS) {
        val fraction = index / (ARC_SEGMENTS - 1f)
        val stroke = minStroke + (maxStroke - minStroke) * fraction * fraction
        val radius = tailRadius + (outerRadius - tailRadius) * fraction
        val color = lerp(speedGaugeArcTail, speedGaugeArcHead, fraction)

        // Segments overlap by a hair so no seams show between them.
        val startAngle = SPEED_GAUGE_START_ANGLE + index * segmentDegrees
        drawArc(
            color = color,
            startAngle = startAngle,
            sweepAngle = segmentDegrees * 1.35f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
    }

    // Rounded cap on the leading end.
    val headAngle = Math.toRadians((SPEED_GAUGE_START_ANGLE + sweptDegrees).toDouble())
    drawCircle(
        color = speedGaugeArcHead,
        radius = maxStroke / 2f,
        center = Offset(
            x = center.x + outerRadius * cos(headAngle).toFloat(),
            y = center.y + outerRadius * sin(headAngle).toFloat(),
        ),
    )
}

private fun DrawScope.drawGaugeLabels(
    center: Offset,
    labelRadius: Float,
    paint: android.graphics.Paint,
    baselineShift: Float,
) {
    val lastIndex = speedGaugeLabels.lastIndex.coerceAtLeast(1)
    speedGaugeLabels.forEachIndexed { index, label ->
        val angle = Math.toRadians(gaugeAngleAt(index / lastIndex.toFloat()).toDouble())
        drawContext.canvas.nativeCanvas.drawText(
            label,
            center.x + labelRadius * cos(angle).toFloat(),
            center.y + labelRadius * sin(angle).toFloat() + baselineShift,
            paint,
        )
    }
}

/** Tapered pointer: wide at the hub, sharp at the tip. */
private fun DrawScope.drawNeedle(
    center: Offset,
    length: Float,
    angleDegrees: Float,
    baseHalfWidth: Float,
) {
    val radians = Math.toRadians(angleDegrees.toDouble())
    val dirX = cos(radians).toFloat()
    val dirY = sin(radians).toFloat()
    // Perpendicular to the needle, used to spread the base.
    val normalX = -dirY
    val normalY = dirX

    val tip = Offset(center.x + length * dirX, center.y + length * dirY)
    val baseLeft = Offset(center.x + normalX * baseHalfWidth, center.y + normalY * baseHalfWidth)
    val baseRight = Offset(center.x - normalX * baseHalfWidth, center.y - normalY * baseHalfWidth)

    val needle = Path().apply {
        moveTo(baseLeft.x, baseLeft.y)
        lineTo(tip.x, tip.y)
        lineTo(baseRight.x, baseRight.y)
        close()
    }

    drawPath(
        path = needle,
        brush = Brush.linearGradient(
            colors = listOf(speedGaugeArcHead, speedGaugeArcTail),
            start = tip,
            end = center,
        ),
    )
}

/** Hub with the soft halo the design shows behind the pivot. */
private fun DrawScope.drawHub(center: Offset, radius: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                speedGaugeArcHead.copy(alpha = 0.28f),
                Color.Transparent,
            ),
            center = center,
            radius = radius * 2.6f,
        ),
        radius = radius * 2.6f,
        center = center,
    )
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(speedGaugeArcHead, speedGaugeArcTail),
            start = Offset(center.x - radius, center.y - radius),
            end = Offset(center.x + radius, center.y + radius),
        ),
        radius = radius,
        center = center,
    )
}
