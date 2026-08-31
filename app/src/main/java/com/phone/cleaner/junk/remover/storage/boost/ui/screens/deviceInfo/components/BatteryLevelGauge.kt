package com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import kotlin.math.PI
import kotlin.math.sin

private val RingColor = Color(0xFFEDF0F6)
private val WaveBackColor = Color(0xFFF1B921)
private val WaveFrontColor = Color(0xFFFFC527)

private const val WAVE_POINTS = 64
private const val WAVE_AMPLITUDE_RATIO = 0.04f

/**
 * The battery level, drawn as liquid filling a circle.
 *
 * The fill line is the level, so the shape carries the reading rather than decorating a
 * number: a nearly empty battery is a sliver at the bottom of the ring. Two waves at
 * opposite phase give the surface the depth the design has.
 */
@Composable
internal fun BatteryLevelGauge(
    levelPercent: Int,
    modifier: Modifier = Modifier,
) {
    val level = levelPercent.coerceIn(0, 100)

    Box(
        modifier = modifier.size(100.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 3.dp.toPx()
            val radius = (size.minDimension - strokeWidth) / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            // The liquid is clipped to the ring's inside, so it never spills over the edge.
            val fillPath = Path().apply {
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        center = center,
                        radius = radius,
                    ),
                )
            }

            clipPath(fillPath) {
                val surfaceY = size.height * (1f - level / 100f)
                val amplitude = size.height * WAVE_AMPLITUDE_RATIO

                drawWave(surfaceY = surfaceY, amplitude = amplitude, phase = 0f, color = WaveBackColor)
                drawWave(
                    surfaceY = surfaceY,
                    amplitude = amplitude,
                    phase = PI.toFloat(),
                    color = WaveFrontColor,
                )
            }

            drawCircle(
                color = RingColor,
                radius = radius,
                center = center,
                style = Stroke(width = strokeWidth),
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.device_info_percent, level),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
            Text(
                text = stringResource(R.string.device_info_battery_level),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}

/**
 * One wavy surface and everything below it.
 *
 * [phase] shifts the crest so a second wave drawn over the first reads as a second layer
 * of liquid rather than as the same line drawn twice.
 */
private fun DrawScope.drawWave(
    surfaceY: Float,
    amplitude: Float,
    phase: Float,
    color: Color,
) {
    // A full level has no surface to draw: the circle is simply full.
    if (surfaceY <= 0f) {
        drawRect(color = color)
        return
    }

    val path = Path().apply {
        moveTo(0f, surfaceY)

        repeat(WAVE_POINTS + 1) { index ->
            val x = size.width * index / WAVE_POINTS
            val angle = 2f * PI.toFloat() * index / WAVE_POINTS + phase
            lineTo(x, surfaceY + amplitude * sin(angle))
        }

        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }

    drawPath(path = path, color = color)
}
