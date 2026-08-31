package com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.DeviceInfoUiState

// Wider than the design's 43dp: a throughput label ("1.05 Mbps") is longer than the
// frequency ones the design was drawn with, and would otherwise be clipped.
internal val ChartAxisWidth = 56.dp
internal val ChartHeight = 119.dp

private val GridColor = Color(0x14222B45)

private const val SERIES_FILL_ALPHA = 0.35f
private const val SMOOTHING = 0.4f

/** One line on the chart: its readings, oldest first, and the colour it is drawn in. */
@Immutable
internal data class ChartSeries(
    val values: List<Float>,
    val color: Color,
)

/**
 * The rolling sixty seconds behind the Processor and Network tabs.
 *
 * The x axis is always a full minute wide whether or not a minute of readings has been
 * taken yet, so the line grows in from the right rather than stretching to fill the plot
 * and making three seconds of data look like a minute of it.
 */
@Composable
internal fun DeviceInfoLineChart(
    series: List<ChartSeries>,
    maxValue: Float,
    axisLabels: List<String>,
    modifier: Modifier = Modifier,
    minValue: Float = 0f,
) {
    val labelStyle = MaterialTheme.typography.labelSmall.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 9.sp,
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .width(ChartAxisWidth)
                    .height(ChartHeight),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                axisLabels.forEach { label ->
                    Text(text = label, style = labelStyle, maxLines = 1)
                }
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(ChartHeight)
                    .padding(start = 6.dp),
            ) {
                repeat(axisLabels.size) { index ->
                    val y = size.height * index / (axisLabels.size - 1).toFloat()
                    drawLine(
                        color = GridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f,
                    )
                }

                if (maxValue <= minValue) return@Canvas

                series.forEach { line -> drawSeries(line, minValue, maxValue) }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = ChartAxisWidth + 6.dp, top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Sixty seconds ago on the left, the newest reading on the right.
            (SECONDS_AXIS_START downTo SECONDS_AXIS_STEP step SECONDS_AXIS_STEP).forEach { seconds ->
                Text(
                    text = stringResource(R.string.device_info_chart_seconds, seconds),
                    style = labelStyle,
                    maxLines = 1,
                )
            }
            Text(
                text = stringResource(R.string.device_info_chart_now),
                style = labelStyle,
                maxLines = 1,
            )
        }
    }
}

/**
 * One line, smoothed, with the area beneath it faded out.
 *
 * The curve is a cubic through the readings rather than straight segments, which is what
 * the design draws; the control points are horizontal offsets from each pair of readings,
 * so the curve stays between them and never overshoots into a value never measured.
 */
private fun DrawScope.drawSeries(series: ChartSeries, minValue: Float, maxValue: Float) {
    val values = series.values
    if (values.size < 2) return

    val span = maxValue - minValue
    val slotWidth = size.width / (DeviceInfoUiState.CHART_SAMPLE_COUNT - 1).toFloat()
    // Readings fill the plot from the right, so a partial minute is drawn where it belongs.
    val startIndex = DeviceInfoUiState.CHART_SAMPLE_COUNT - values.size

    val points = values.mapIndexed { index, value ->
        Offset(
            x = (startIndex + index) * slotWidth,
            y = size.height * (1f - ((value - minValue) / span).coerceIn(0f, 1f)),
        )
    }

    val linePath = Path().apply {
        moveTo(points.first().x, points.first().y)

        points.zipWithNext { from, to ->
            val controlOffset = (to.x - from.x) * SMOOTHING
            cubicTo(
                from.x + controlOffset, from.y,
                to.x - controlOffset, to.y,
                to.x, to.y,
            )
        }
    }

    val fillPath = Path().apply {
        addPath(linePath)
        lineTo(points.last().x, size.height)
        lineTo(points.first().x, size.height)
        close()
    }

    drawPath(
        path = fillPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                series.color.copy(alpha = SERIES_FILL_ALPHA),
                Color.Transparent,
            ),
        ),
    )

    drawPath(
        path = linePath,
        color = series.color,
        style = Stroke(width = 1.5.dp.toPx()),
    )
}

private const val SECONDS_AXIS_START = 60
private const val SECONDS_AXIS_STEP = 10
