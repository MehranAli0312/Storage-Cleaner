package com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.util.usage.HOURS_PER_DAY

private val AxisLabelWidth = 30.dp
private val AxisLabelGap = 10.dp
private val PlotHeight = 68.dp
private val BarWidth = 8.dp

/** Width given to every hour so all 24 stay legible instead of being squeezed to fit. */
private val HourSlotWidth = 24.dp

private val GridPercents = intArrayOf(100, 50, 0)
private const val HOUR_LABEL_STEP = 4

/**
 * Hourly screen-on chart. Each bar is the share of that hour the screen was on, so an
 * all-zero day simply renders an empty grid instead of inventing a shape.
 *
 * The full 24-hour day is always laid out at [HourSlotWidth] per hour and scrolls
 * horizontally; the percentage axis and its grid lines stay pinned to the viewport.
 * Bars and hour labels share one [rememberScrollState] so they can never drift apart.
 */
@Composable
internal fun BatteryUsageChart(
    hourlyScreenOn: List<Float>,
    modifier: Modifier = Modifier,
) {
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
    val barColor = MaterialTheme.colorScheme.primary
    val axisStyle = MaterialTheme.typography.labelLarge.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 10.sp,
    )
    val scrollState = rememberScrollState()
    val dayWidth = HourSlotWidth * HOURS_PER_DAY

    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .width(AxisLabelWidth)
                    .height(PlotHeight),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                GridPercents.forEach { percent ->
                    Text(
                        text = stringResource(R.string.battery_usage_chart_percent, percent),
                        style = axisStyle,
                    )
                }
            }

            Spacer(Modifier.width(AxisLabelGap))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(PlotHeight),
            ) {
                // Grid lines belong to the axis, so they span the viewport and do not scroll.
                Canvas(modifier = Modifier.fillMaxSize()) {
                    GridPercents.forEach { percent ->
                        val y = size.height * (1f - percent / 100f)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1f,
                        )
                    }
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxHeight()
                        .horizontalScroll(scrollState)
                        .width(dayWidth),
                ) {
                    val barWidthPx = BarWidth.toPx()
                    val slotWidthPx = HourSlotWidth.toPx()

                    hourlyScreenOn.take(HOURS_PER_DAY).forEachIndexed { hour, fraction ->
                        if (fraction <= 0f) return@forEachIndexed
                        val barHeight = size.height * fraction.coerceIn(0f, 1f)
                        val left = slotWidthPx * hour + (slotWidthPx - barWidthPx) / 2f
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(left, size.height - barHeight),
                            size = Size(barWidthPx, barHeight),
                            cornerRadius = CornerRadius(barWidthPx / 2f, barWidthPx / 2f),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = AxisLabelWidth + AxisLabelGap)
                .horizontalScroll(scrollState),
        ) {
            repeat(HOURS_PER_DAY) { hour ->
                Box(modifier = Modifier.width(HourSlotWidth)) {
                    if (hour % HOUR_LABEL_STEP == 0) {
                        Text(
                            text = stringResource(
                                R.string.battery_usage_chart_hour,
                                if (hour % 12 == 0) 12 else hour % 12,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            style = axisStyle,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}
