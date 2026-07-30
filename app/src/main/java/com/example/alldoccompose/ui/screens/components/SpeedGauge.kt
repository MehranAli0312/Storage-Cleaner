package com.example.alldoccompose.ui.screens.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alldoccompose.R
import com.example.alldoccompose.util.toSpeedDisplay
import kotlin.math.cos
import kotlin.math.sin

private val gaugeScale = listOf(0f, 5f, 10f, 50f, 100f, 250f, 500f, 750f, 1000f)
private val gaugeLabels = listOf("0", "5", "10", "50", "100", "250", "500", "750", "1k")

private val premiumStart = Color(0xFF8A7BFF)
private val premiumCenter = Color(0xFF41D1FF)
private val premiumEnd = Color(0xFF27F7C6)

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
    val infiniteTransition = rememberInfiniteTransition(label = "gaugeEffects")
    val shimmerShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerShift",
    )
    val rippleProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "rippleProgress",
    )
    val speedDisplay = animatedSpeed.toSpeedDisplay()
    val density = LocalDensity.current
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val labelTextSizePx = with(density) { 11.sp.toPx() }
    val labelColorArgb = onSurfaceColor
        .copy(alpha = 0.72f)
        .let { c ->
            android.graphics.Color.argb(
                (c.alpha * 255).toInt(),
                (c.red * 255).toInt(),
                (c.green * 255).toInt(),
                (c.blue * 255).toInt(),
            )
        }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
    ) {
        val radiusDp = maxWidth / 2 - 10.dp
        val canvasHeight = radiusDp + 44.dp

        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(
                modifier = Modifier
                    .padding(top = 22.dp, bottom = 50.dp)
                    .fillMaxWidth()
                    .height(canvasHeight),
            )
            {
                val trackStroke = 17.dp.toPx()
                val activeStroke = 18.dp.toPx()
                val radius = size.width / 2f - 10.dp.toPx()
                val center = Offset(size.width / 2f, radius + 8.dp.toPx())
                val arcSize = Size(radius * 2f, radius * 2f)
                val topLeft = Offset(center.x - radius, center.y - radius)
                val needleAngle = speedToAngle(animatedSpeed)
                val activeSweep = 180f - needleAngle

                // Subtle base track.
                drawArc(
                    color = onSurfaceColor.copy(alpha = 0.10f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = trackStroke, cap = StrokeCap.Round),
                )

                if (activeSweep > 0f) {
                    // Premium gradient with shifting shimmer for a luxury look.
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                premiumStart,
                                premiumCenter.copy(alpha = 0.85f),
                                premiumEnd,
                                premiumStart.copy(alpha = 0.85f),
                            ),
                            center = center.copy(
                                x = center.x + (shimmerShift - 0.5f) * 24.dp.toPx(),
                            ),
                        ),
                        startAngle = 180f,
                        sweepAngle = activeSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = activeStroke, cap = StrokeCap.Round),
                    )
                }

                val tickOuterRadius = radius - 6.dp.toPx()
                val tickInnerRadius = radius - 22.dp.toPx()
                val majorTickInnerRadius = radius - 28.dp.toPx()
                repeat(49) { tickIndex ->
                    val angle = 180f - (tickIndex / 48f) * 180f
                    val radians = Math.toRadians(angle.toDouble())
                    val isMajor = tickIndex % 6 == 0
                    val startR = if (isMajor) majorTickInnerRadius else tickInnerRadius
                    val alpha = if (isMajor) 0.55f else 0.24f
                    val tickColor = if (angle >= needleAngle) {
                        onSurfaceColor.copy(alpha = alpha)
                    } else {
                        premiumCenter.copy(alpha = if (isMajor) 0.60f else 0.34f)
                    }
                    val start = Offset(
                        x = center.x + startR * cos(radians).toFloat(),
                        y = center.y - startR * sin(radians).toFloat(),
                    )
                    val end = Offset(
                        x = center.x + tickOuterRadius * cos(radians).toFloat(),
                        y = center.y - tickOuterRadius * sin(radians).toFloat(),
                    )
                    drawLine(
                        color = tickColor,
                        start = start,
                        end = end,
                        strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.3.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }

                val labelRadius = radius - 44.dp.toPx()
                gaugeLabels.forEachIndexed { index, label ->
                    val angleDegrees = 180f - (index * 180f / (gaugeLabels.size - 1))
                    val angleRadians = Math.toRadians(angleDegrees.toDouble())
                    val labelOffset = Offset(
                        x = center.x + labelRadius * cos(angleRadians).toFloat(),
                        y = center.y - labelRadius * sin(angleRadians).toFloat(),
                    )
                    drawContext.canvas.nativeCanvas.drawText(
                        label,
                        labelOffset.x,
                        labelOffset.y + 4.dp.toPx(),
                        android.graphics.Paint().apply {
                            color = labelColorArgb
                            textSize = labelTextSizePx
                            textAlign = android.graphics.Paint.Align.CENTER
                            isAntiAlias = true
                        },
                    )
                }

                val needleLength = radius - 34.dp.toPx()
                val needleRadians = Math.toRadians(needleAngle.toDouble())
                val needleEnd = Offset(
                    x = center.x + needleLength * cos(needleRadians).toFloat(),
                    y = center.y - needleLength * sin(needleRadians).toFloat(),
                )

                // Needle glow + solid needle.
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            premiumCenter.copy(alpha = 0.3f),
                            premiumEnd.copy(alpha = 0.85f),
                        ),
                        start = center,
                        end = needleEnd,
                    ),
                    start = center,
                    end = needleEnd,
                    strokeWidth = 9.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.95f),
                    start = center,
                    end = needleEnd,
                    strokeWidth = 3.5.dp.toPx(),
                    cap = StrokeCap.Round,
                )

                // Ripple effect around the hub.
                val rippleBase = 11.dp.toPx()
                val rippleRadius = rippleBase + rippleProgress * 16.dp.toPx()
                val rippleAlpha = (1f - rippleProgress) * 0.30f
                drawCircle(
                    color = premiumCenter.copy(alpha = rippleAlpha),
                    radius = rippleRadius,
                    center = center,
                    style = Stroke(width = 2.dp.toPx()),
                )
                val rippleRadius2 = rippleBase + ((rippleProgress + 0.45f) % 1f) * 16.dp.toPx()
                val rippleAlpha2 = (1f - ((rippleProgress + 0.45f) % 1f)) * 0.24f
                drawCircle(
                    color = premiumStart.copy(alpha = rippleAlpha2),
                    radius = rippleRadius2,
                    center = center,
                    style = Stroke(width = 1.6.dp.toPx()),
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White,
                            premiumCenter.copy(alpha = 0.95f),
                            premiumStart.copy(alpha = 0.9f),
                        ),
                        center = center,
                        radius = 16.dp.toPx(),
                    ),
                    radius = 12.dp.toPx(),
                    center = center,
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.95f),
                    radius = 3.dp.toPx(),
                    center = center,
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                Text(
                    text = speedDisplay.value,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 30.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.ic_speed_download),
                        contentDescription = null,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = speedDisplay.unit,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        ),
                    )
                }
            }
        }
    }
}

private fun speedToAngle(speedMbps: Float): Float {
    val clamped = speedMbps.coerceIn(0f, 1000f)
    val segmentCount = gaugeScale.lastIndex
    for (index in 0 until segmentCount) {
        val startValue = gaugeScale[index]
        val endValue = gaugeScale[index + 1]
        if (clamped <= endValue) {
            val fraction = if (endValue == startValue) {
                0f
            } else {
                (clamped - startValue) / (endValue - startValue)
            }
            val startAngle = 180f - (index * 180f / segmentCount)
            val endAngle = 180f - ((index + 1) * 180f / segmentCount)
            return startAngle - fraction * (startAngle - endAngle)
        }
    }
    return 0f
}
