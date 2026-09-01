package com.phone.cleaner.junk.remover.storage.boost.ui.common.chart

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import kotlin.math.roundToInt

private val PlotHeight = 96.dp
private val LineStroke = 2.dp
private val PointRadius = 4.dp
private val PointRingRadius = 7.dp

/** Wide enough for the longest figure a caller writes, and the box the callout is nudged in. */
private val CalloutWidth = 72.dp

/**
 * A run of equal slots drawn as one continuous line — a week of days, a day of hours, a
 * month of days.
 *
 * Deliberately not bars: bars turn every series into the same picket fence, and they need a
 * labelled axis and grid lines behind them to be readable at all. A line carries the shape on
 * its own, so the plot keeps only what the shape cannot say — the slot names underneath, and
 * the one value worth pointing at.
 *
 * The chart knows nothing about what it is drawing. [values] are whatever the caller
 * measured, and [formatAxis] is the caller's own way of writing one of them down, so the same
 * plot serves durations, counts and byte totals without a branch in here.
 *
 * With [selectedIndex] the chart becomes the caller's date picker: that slot is the one
 * called out, and [onSlotSelected] fires when another is tapped. Without it the chart calls
 * out its own peak instead — a series nobody is choosing from still has one point worth
 * naming.
 *
 * A run with nothing measured draws its baseline and stops: there is no line to interpolate
 * through zeros, and inventing one would show activity that never happened.
 */
@Composable
fun UsageTrendChart(
    values: List<Long>,
    slotLabels: List<String>,
    formatAxis: (Long) -> String,
    modifier: Modifier = Modifier,
    selectedIndex: Int? = null,
    onSlotSelected: ((Int) -> Unit)? = null,
    isSlotSelectable: (Int) -> Boolean = { true },
) {
    val lineColor = AppMainColor
    val fillBrush = remember(lineColor) {
        Brush.verticalGradient(
            colors = listOf(lineColor.copy(alpha = 0.15f), Color.Transparent),
        )
    }
    val baselineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
    val labelStyle = MaterialTheme.typography.labelMedium.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
    )

    val peak = remember(values) { values.maxOrNull() ?: 0L }

    // A chosen slot is always the one called out, even at zero: the caller is asking about
    // that slot, and quietly pointing somewhere else would answer a different question.
    // Without a choice the busiest slot is the only one worth naming.
    val highlightIndex = when {
        selectedIndex != null -> selectedIndex.takeIf { it in values.indices }
        peak <= 0L -> null
        else -> values.indexOfFirst { it == peak }.takeIf { it >= 0 }
    }

    var plotWidthPx by remember { mutableIntStateOf(0) }
    val calloutWidthPx = with(LocalDensity.current) { CalloutWidth.roundToPx() }

    // The gesture detector is keyed on the slot count alone, so it survives every other
    // recomposition; the callbacks are read through these rather than captured, which keeps
    // a fresh lambda from tearing the detector down and rebuilding it on each frame.
    val currentOnSlotSelected by rememberUpdatedState(onSlotSelected)
    val currentIsSlotSelectable by rememberUpdatedState(isSlotSelectable)
    val slotCount = values.size

    Column(modifier = modifier.fillMaxWidth()) {
        if (highlightIndex != null) {
            HighlightCallout(
                text = formatAxis(values[highlightIndex]),
                index = highlightIndex,
                slotCount = values.size,
                plotWidthPx = plotWidthPx,
                calloutWidthPx = calloutWidthPx,
                color = lineColor,
            )

            Spacer(Modifier.height(6.dp))
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(PlotHeight)
                .onSizeChanged { plotWidthPx = it.width }
                .then(
                    if (onSlotSelected != null && slotCount > 1) {
                        Modifier.pointerInput(slotCount) {
                            detectTapGestures { offset ->
                                val slot = slotAt(
                                    x = offset.x,
                                    width = size.width.toFloat(),
                                    slotCount = slotCount,
                                )
                                if (currentIsSlotSelectable(slot)) {
                                    currentOnSlotSelected?.invoke(slot)
                                }
                            }
                        }
                    } else {
                        Modifier
                    },
                ),
        ) {
            drawLine(
                color = baselineColor,
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height),
                strokeWidth = 1f,
            )

            if (values.size < 2) return@Canvas

            val strokePx = LineStroke.toPx()
            val usableHeight = (size.height - strokePx * 2f).coerceAtLeast(1f)
            val step = size.width / (values.size - 1).toFloat()

            val points = values.mapIndexed { index, value ->
                val fraction = if (peak > 0L) {
                    (value.toFloat() / peak).coerceIn(0f, 1f)
                } else {
                    0f
                }
                Offset(
                    x = step * index,
                    y = strokePx + usableHeight * (1f - fraction),
                )
            }

            // Nothing measured means no line to draw — but a chosen slot still gets its
            // marker, so the reader can see which one they are on.
            if (peak > 0L) {
                val linePath = smoothPathThrough(points)

                drawPath(
                    path = Path().apply {
                        addPath(linePath)
                        lineTo(points.last().x, size.height)
                        lineTo(points.first().x, size.height)
                        close()
                    },
                    brush = fillBrush,
                )

                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }

            if (highlightIndex != null && (peak > 0L || selectedIndex != null)) {
                val point = points[highlightIndex]

                // A vertical guide ties the marker to its label under the plot, which is
                // what makes the chart readable as a picker rather than a graph.
                if (selectedIndex != null) {
                    drawLine(
                        color = lineColor.copy(alpha = 0.25f),
                        start = Offset(point.x, point.y),
                        end = Offset(point.x, size.height),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                drawCircle(
                    color = lineColor.copy(alpha = 0.18f),
                    radius = PointRingRadius.toPx(),
                    center = point,
                )
                drawCircle(color = lineColor, radius = PointRadius.toPx(), center = point)
            }
        }

        if (slotLabels.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                slotLabels.forEachIndexed { index, label ->
                    Box(modifier = Modifier.weight(1f)) {
                        Text(
                            text = label,
                            modifier = Modifier.fillMaxWidth(),
                            // The chosen slot names itself in the line's own colour, so the
                            // marker above and the label below read as one selection.
                            style = if (index == selectedIndex) {
                                labelStyle.copy(
                                    color = lineColor,
                                    fontWeight = FontWeight.Bold,
                                )
                            } else {
                                labelStyle
                            },
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

/**
 * The highlighted value, sitting over its own point rather than on a fixed axis.
 *
 * It is nudged back inside the plot at either end, so a peak that lands on the first or last
 * slot is not half cut off by the edge it happens to fall on.
 */
@Composable
private fun HighlightCallout(
    text: String,
    index: Int,
    slotCount: Int,
    plotWidthPx: Int,
    calloutWidthPx: Int,
    color: Color,
) {
    val offsetX = remember(index, slotCount, plotWidthPx, calloutWidthPx) {
        if (plotWidthPx <= 0 || slotCount <= 1) {
            0
        } else {
            val centre = plotWidthPx.toFloat() * index / (slotCount - 1)
            (centre - calloutWidthPx / 2f)
                .roundToInt()
                .coerceIn(0, (plotWidthPx - calloutWidthPx).coerceAtLeast(0))
        }
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = text,
            modifier = Modifier
                .offset { IntOffset(offsetX, 0) }
                .width(CalloutWidth),
            style = MaterialTheme.typography.labelLarge.copy(
                color = color,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

/**
 * Which slot a tap at [x] lands on.
 *
 * Points sit at the ends of the plot rather than in the middle of columns, so the catchment
 * is half a step either side — a tap on the very first or last point has only half a slot to
 * hit otherwise.
 */
private fun slotAt(x: Float, width: Float, slotCount: Int): Int {
    if (slotCount <= 1 || width <= 0f) return 0
    val step = width / (slotCount - 1)
    return (x / step).roundToInt().coerceIn(0, slotCount - 1)
}

/**
 * A quadratic curve through every point, each segment bending toward the midpoint between
 * its neighbours.
 *
 * Midpoint smoothing rather than a spline through the raw points on purpose: a spline can
 * overshoot below the baseline between two low readings and draw usage that was never
 * measured.
 */
private fun smoothPathThrough(points: List<Offset>): Path = Path().apply {
    if (points.isEmpty()) return@apply

    moveTo(points.first().x, points.first().y)

    for (index in 0 until points.lastIndex) {
        val current = points[index]
        val next = points[index + 1]
        quadraticTo(
            x1 = current.x,
            y1 = current.y,
            x2 = (current.x + next.x) / 2f,
            y2 = (current.y + next.y) / 2f,
        )
    }

    lineTo(points.last().x, points.last().y)
}
