package com.example.alldoccompose.ui.screens.components

import androidx.compose.animation.core.animateFloatAsState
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
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.util.toSpeedDisplay
import kotlin.math.cos
import kotlin.math.sin

private val gaugeScale = listOf(0f, 5f, 10f, 50f, 100f, 250f, 500f, 750f, 1000f)
private val gaugeLabels = listOf("0", "5", "10", "50", "100", "250", "500", "750", "1k")

@Composable
fun SpeedGauge(
    speedMbps: Float,
    modifier: Modifier = Modifier,
) {
    val animatedSpeed by animateFloatAsState(
        targetValue = speedMbps,
        animationSpec = tween(durationMillis = 400),
        label = "speedGauge",
    )
    val density = LocalDensity.current
    val labelTextSizePx = with(density) { 11.sp.toPx() }
    val labelColorArgb = MaterialTheme.colorScheme.onSurface
        .copy(alpha = 0.65f)
        .let { c ->
            android.graphics.Color.argb(
                (c.alpha * 255).toInt(),
                (c.red * 255).toInt(),
                (c.green * 255).toInt(),
                (c.blue * 255).toInt(),
            )
        }
    val speedDisplay = animatedSpeed.toSpeedDisplay()
    val horizontalPadding = 24.dp
    val hubRadius = 10.dp
    val arcPadding = 8.dp

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding),
    ) {
        val radiusDp = maxWidth / 2 - arcPadding
        val canvasHeight = radiusDp + hubRadius + 14.dp

        Box(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Canvas(
                modifier = Modifier
                    .padding(top = 30.dp, bottom = 30.dp)
                    .fillMaxWidth()
                    .height(canvasHeight),
            )
            {
                val strokeWidth = 16.dp.toPx()
                val hubRadiusPx = hubRadius.toPx()
                val arcPaddingPx = arcPadding.toPx()
                val radius = size.width / 2f - arcPaddingPx
                val pivot = Offset(
                    x = size.width / 2f,
                    y = radius,
                )
                val arcSize = Size(radius * 2f, radius * 2f)
                val topLeft = Offset(pivot.x - radius, pivot.y - radius)

                drawArc(
                    color = AppMainColor.copy(alpha = 0.12f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Square),
                )

                val needleAngle = speedToAngle(animatedSpeed)
                val activeSweep = 180f - needleAngle
                if (activeSweep > 0f) {
                    drawArc(
                        brush = Brush.horizontalGradient(
                            colors = listOf(AppMainColor.copy(alpha = 0.85f), AppMainColor),
                        ),
                        startAngle = 180f,
                        sweepAngle = activeSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Square),
                    )
                }

                val labelRadius = radius - 32.dp.toPx()
                gaugeLabels.forEachIndexed { index, label ->
                    val angleDegrees = 180f - (index * 180f / (gaugeLabels.size - 1))
                    val angleRadians = Math.toRadians(angleDegrees.toDouble())
                    val labelOffset = Offset(
                        x = pivot.x + labelRadius * cos(angleRadians).toFloat(),
                        y = pivot.y - labelRadius * sin(angleRadians).toFloat(),
                    )
                    drawContext.canvas.nativeCanvas.apply {
                        val paint = android.graphics.Paint().apply {
                            color = labelColorArgb
                            textSize = labelTextSizePx
                            textAlign = android.graphics.Paint.Align.CENTER
                            isAntiAlias = true
                        }
                        drawText(label, labelOffset.x, labelOffset.y + 4.dp.toPx(), paint)
                    }
                }

                val needleLength = radius - 36.dp.toPx()
                val needleRadians = Math.toRadians(needleAngle.toDouble())
                val needleEnd = Offset(
                    x = pivot.x + needleLength * cos(needleRadians).toFloat(),
                    y = pivot.y - needleLength * sin(needleRadians).toFloat(),
                )
                drawLine(
                    color = AppMainColor,
                    start = Offset(pivot.x, (pivot.y - 100f)),
                    end = needleEnd,
                    strokeWidth = 8.dp.toPx(),
                    cap = StrokeCap.Square,
                )
                drawCircle(
                    color = Color.White,
                    radius = hubRadiusPx + 3.dp.toPx(),
                    center = Offset(pivot.x, (pivot.y - 100f)),
                )
                drawCircle(
                    color = AppMainColor,
                    radius = hubRadiusPx,
                    center = Offset(pivot.x, (pivot.y - 100f)),
                )
                drawCircle(
                    color = Color.White,
                    radius = 3.dp.toPx(),
                    center = Offset(pivot.x, (pivot.y - 100f)),
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
            )
            {
                Text(
                    text = speedDisplay.value,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 24.sp,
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
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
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
