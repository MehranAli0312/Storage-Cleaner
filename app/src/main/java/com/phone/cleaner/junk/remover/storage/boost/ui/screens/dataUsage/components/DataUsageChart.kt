package com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.pow

internal val ChartAxisLabelWidth = 34.dp
internal val ChartPlotHeight = 79.dp
private val AxisTextColor = Color(0xFF222B45)
private val GridColor = Color(0x14222B45)

private const val BAR_WIDTH_RATIO = 0.45f
private const val KILOBYTE = 1024.0

/**
 * Daily traffic across the whole selected month.
 *
 * Every day of the month gets a slot whether or not it has data, so the axis is the shape
 * of the month rather than the shape of the days that happened to have traffic. A month
 * with no traffic draws an empty grid instead of inventing a scale.
 */
@Composable
internal fun DataUsageChart(
    dailyBytes: List<Long>,
    modifier: Modifier = Modifier,
) {
    val axis = remember(dailyBytes) { ChartAxis.forPeak(dailyBytes.maxOrNull() ?: 0L) }
    val labelStyle = MaterialTheme.typography.labelMedium.copy(
        color = AxisTextColor,
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .width(ChartAxisLabelWidth)
                    .height(ChartPlotHeight),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                axis.labels.forEach { label ->
                    Text(text = label, style = labelStyle)
                }
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(ChartPlotHeight)
                    .padding(start = 6.dp),
            ) {
                // Grid lines sit behind the bars at the same three stops as the labels.
                repeat(axis.labels.size) { index ->
                    val y = size.height * index / (axis.labels.size - 1).toFloat()
                    drawLine(
                        color = GridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f,
                    )
                }

                if (dailyBytes.isEmpty() || axis.maxBytes <= 0L) return@Canvas

                val slotWidth = size.width / dailyBytes.size
                val barWidth = slotWidth * BAR_WIDTH_RATIO
                val radius = CornerRadius(barWidth / 2f, barWidth / 2f)

                dailyBytes.forEachIndexed { index, bytes ->
                    if (bytes <= 0L) return@forEachIndexed

                    val fraction = (bytes.toFloat() / axis.maxBytes).coerceIn(0f, 1f)
                    val barHeight = size.height * fraction

                    drawRoundRect(
                        color = AppMainColor,
                        topLeft = Offset(
                            x = index * slotWidth + (slotWidth - barWidth) / 2f,
                            y = size.height - barHeight,
                        ),
                        size = Size(barWidth, barHeight),
                        cornerRadius = radius,
                    )
                }
            }
        }

        if (dailyBytes.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = ChartAxisLabelWidth + 6.dp, top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // First, middle and last day of the month, as the design marks them.
                listOf(1, (dailyBytes.size + 1) / 2, dailyBytes.size).forEach { day ->
                    Text(text = day.toString(), style = labelStyle)
                }
            }
        }
    }
}

/**
 * The scale the bars are drawn against: a rounded-up ceiling and its three labels.
 *
 * The ceiling is rounded to a readable step so the top label is a number someone can
 * actually read off, rather than the exact peak to two decimal places.
 */
private data class ChartAxis(
    val maxBytes: Long,
    val labels: List<String>,
) {
    companion object {

        fun forPeak(peakBytes: Long): ChartAxis {
            if (peakBytes <= 0L) {
                return ChartAxis(maxBytes = 0L, labels = listOf("", "", "0"))
            }

            val unit = Unit.forBytes(peakBytes)
            val peakInUnit = peakBytes / unit.factor
            val step = niceStep(peakInUnit / 2.0)
            val topInUnit = ceil(peakInUnit / step) * step

            return ChartAxis(
                maxBytes = (topInUnit * unit.factor).toLong(),
                // Top to bottom, matching the column that renders them.
                labels = listOf(topInUnit, topInUnit / 2.0, 0.0).map { value ->
                    unit.format(value)
                },
            )
        }

        /** Rounds up to 1, 2 or 5 times a power of ten so the halfway label stays whole. */
        private fun niceStep(rawStep: Double): Double {
            if (rawStep <= 0.0) return 1.0
            val magnitude = 10.0.pow(kotlin.math.floor(kotlin.math.log10(rawStep)))
            val normalised = rawStep / magnitude
            val rounded = when {
                normalised <= 1.0 -> 1.0
                normalised <= 2.0 -> 2.0
                normalised <= 5.0 -> 5.0
                else -> 10.0
            }
            return rounded * magnitude
        }
    }

    private enum class Unit(val factor: Double, val suffix: String) {
        KB(KILOBYTE, "KB"),
        MB(KILOBYTE * KILOBYTE, "MB"),
        GB(KILOBYTE * KILOBYTE * KILOBYTE, "GB");

        fun format(value: Double): String {
            val rendered = if (value >= 10.0 || value == kotlin.math.floor(value)) {
                value.toLong().toString()
            } else {
                String.format(Locale.getDefault(), "%.1f", value)
            }
            return rendered + suffix
        }

        companion object {
            fun forBytes(bytes: Long): Unit = when {
                bytes >= GB.factor -> GB
                bytes >= MB.factor -> MB
                else -> KB
            }
        }
    }
}
