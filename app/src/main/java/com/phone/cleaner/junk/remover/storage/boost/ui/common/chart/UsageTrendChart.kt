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
import com.phone.cleaner.junk.remover.storage.boost.ui.common.LtrLayout
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import kotlin.math.roundToInt

private val PlotHeight = 96.dp
private val LineStroke = 2.dp
private val PointRadius = 4.dp
private val PointRingRadius = 7.dp

private val CalloutWidth = 72.dp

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

    val highlightIndex = when {
        selectedIndex != null -> selectedIndex.takeIf { it in values.indices }
        peak <= 0L -> null
        else -> values.indexOfFirst { it == peak }.takeIf { it >= 0 }
    }

    var plotWidthPx by remember { mutableIntStateOf(0) }
    val calloutWidthPx = with(LocalDensity.current) { CalloutWidth.roundToPx() }

    val currentOnSlotSelected by rememberUpdatedState(onSlotSelected)
    val currentIsSlotSelectable by rememberUpdatedState(isSlotSelectable)
    val slotCount = values.size

    LtrLayout {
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
}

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

private fun slotAt(x: Float, width: Float, slotCount: Int): Int {
    if (slotCount <= 1 || width <= 0f) return 0
    val step = width / (slotCount - 1)
    return (x / step).roundToInt().coerceIn(0, slotCount - 1)
}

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
