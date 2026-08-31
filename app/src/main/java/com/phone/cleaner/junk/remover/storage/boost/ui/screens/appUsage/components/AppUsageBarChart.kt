package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.util.usage.MINUTE_MS

private val AxisLabelWidth = 26.dp
private val AxisLabelGap = 6.dp
private val PlotHeight = 79.dp
private val AxisTextColor = Color(0xFF222B45)
private val GridColor = Color(0x14222B45)

/** Wide enough to read as a bar for a week; a whole day has to fit thinner ones. */
private val WideBarWidth = 8.dp
private val NarrowBarWidth = 5.dp
private const val WIDE_BAR_SLOT_LIMIT = 12

/**
 * The bars behind a run of equal slots — seven weekdays, or twenty-four hours.
 *
 * The scale is rounded up to a readable stop so the labels are numbers someone can read
 * off, and the middle one is always exactly half the top. A run with nothing in it draws
 * an empty grid rather than inventing a scale to fill.
 */
@Composable
internal fun AppUsageBarChart(
    values: List<Long>,
    metric: AppUsageMetric,
    slotLabels: List<String>,
    modifier: Modifier = Modifier,
) {
    val axis = remember(values, metric) {
        ChartAxis.forPeak(values.maxOrNull() ?: 0L, metric)
    }
    val labelStyle = MaterialTheme.typography.labelMedium.copy(
        color = AxisTextColor,
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
    )
    val barWidth = if (values.size <= WIDE_BAR_SLOT_LIMIT) WideBarWidth else NarrowBarWidth

    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .width(AxisLabelWidth)
                    .height(PlotHeight),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                axis.stops.forEach { stop ->
                    Text(text = axisLabelText(stop, axis.unit), style = labelStyle)
                }
            }

            Spacer(Modifier.width(AxisLabelGap))

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(PlotHeight),
            ) {
                // Grid lines sit behind the bars at the same three stops as the labels.
                repeat(axis.stops.size) { index ->
                    val y = size.height * index / (axis.stops.size - 1).toFloat()
                    drawLine(
                        color = GridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f,
                    )
                }

                if (values.isEmpty() || axis.maxValue <= 0L) return@Canvas

                val slotWidth = size.width / values.size
                val barWidthPx = minOf(barWidth.toPx(), slotWidth)
                val radius = CornerRadius(barWidthPx / 2f, barWidthPx / 2f)

                values.forEachIndexed { index, value ->
                    if (value <= 0L) return@forEachIndexed

                    val fraction = (value.toFloat() / axis.maxValue).coerceIn(0f, 1f)
                    val barHeight = size.height * fraction

                    drawRoundRect(
                        color = AppMainColor,
                        topLeft = Offset(
                            x = index * slotWidth + (slotWidth - barWidthPx) / 2f,
                            y = size.height - barHeight,
                        ),
                        size = Size(barWidthPx, barHeight),
                        cornerRadius = radius,
                    )
                }
            }
        }

        if (slotLabels.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = AxisLabelWidth + AxisLabelGap, top = 8.dp),
            ) {
                slotLabels.forEach { label ->
                    Box(modifier = Modifier.weight(1f)) {
                        Text(
                            text = label,
                            modifier = Modifier.fillMaxWidth(),
                            style = labelStyle,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun axisLabelText(stop: Long?, unit: AxisUnit): String = when {
    stop == null -> ""
    unit == AxisUnit.HOURS -> stringResource(R.string.app_usage_chart_hours, stop.toInt())
    unit == AxisUnit.MINUTES -> stringResource(R.string.app_usage_chart_minutes, stop.toInt())
    else -> stringResource(R.string.app_usage_chart_count, stop.toInt())
}

private enum class AxisUnit { HOURS, MINUTES, COUNT }

/**
 * The scale the bars are drawn against: a rounded-up ceiling and its three stops, top to
 * bottom. A null stop is left blank, which is what an empty chart shows above its zero.
 */
private data class ChartAxis(
    val maxValue: Long,
    val stops: List<Long?>,
    val unit: AxisUnit,
) {
    companion object {

        /**
         * Durations round up to a step a clock reads naturally rather than to a power of
         * ten: an axis topping out at 4h reads better than one topping out at 250 minutes.
         */
        private val DURATION_STEPS_MINUTES =
            longArrayOf(1, 2, 5, 10, 15, 30, 60, 120, 240, 360, 480, 720, 1440)

        private val COUNT_STEPS =
            longArrayOf(1, 2, 5, 10, 20, 50, 100, 200, 500, 1_000, 2_000, 5_000, 10_000)

        fun forPeak(peak: Long, metric: AppUsageMetric): ChartAxis =
            if (metric == AppUsageMetric.SCREEN_TIME) durationAxis(peak) else countAxis(peak)

        private fun durationAxis(peakMs: Long): ChartAxis {
            val peakMinutes = ceilDiv(peakMs, MINUTE_MS)
            if (peakMinutes <= 0L) {
                return ChartAxis(0L, listOf(null, null, 0L), AxisUnit.HOURS)
            }

            // The top is always twice a step, so the middle label is a whole number of
            // whichever unit the axis ends up reading in.
            val step = DURATION_STEPS_MINUTES.firstOrNull { it * 2 >= peakMinutes }
                ?: DURATION_STEPS_MINUTES.last()
            val topMinutes = step * 2
            val inHours = step % MINUTES_PER_HOUR == 0L
            val divisor = if (inHours) MINUTES_PER_HOUR else 1L

            return ChartAxis(
                maxValue = topMinutes * MINUTE_MS,
                stops = listOf(topMinutes / divisor, step / divisor, 0L),
                unit = if (inHours) AxisUnit.HOURS else AxisUnit.MINUTES,
            )
        }

        private fun countAxis(peak: Long): ChartAxis {
            if (peak <= 0L) return ChartAxis(0L, listOf(null, null, 0L), AxisUnit.COUNT)

            val step = COUNT_STEPS.firstOrNull { it * 2 >= peak } ?: peak
            return ChartAxis(
                maxValue = step * 2,
                stops = listOf(step * 2, step, 0L),
                unit = AxisUnit.COUNT,
            )
        }

        private fun ceilDiv(value: Long, divisor: Long): Long =
            (value + divisor - 1) / divisor

        private const val MINUTES_PER_HOUR = 60L
    }
}
