package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.models.AppUsageDonutSegment
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

private val ChartHeight = 200.dp
private val RingDiameter = 180.dp
private val RingStroke = 20.dp
private val LabelGap = 10.dp
private val CenterTextGap = 6.dp

/** Floor for a label's box, so a name anchored close to the edge still gets a usable column. */
private val MinLabelWidth = 48.dp

/** Breathing room kept between the outermost label and the edge of the chart. */
private val LabelEdgePadding = 4.dp

/** Clear air kept between two names stacked in the same column. */
private val LabelVerticalGap = 6.dp

/** A long name wraps once; past that it is trimmed rather than pushed into its neighbours. */
private const val MAX_LABEL_LINES = 2

/** Degrees of white left between wedges, so neighbouring colours stay countable. */
private const val WEDGE_GAP_DEGREES = 2f

/** Below this share a wedge is too thin to hang a readable name off. */
private const val MIN_LABELLED_FRACTION = 0.03f

/** A name, already measured, waiting for its final resting place beside the ring. */
private data class LabelPlacement(
    val layout: TextLayoutResult,
    val onLeft: Boolean,
    val x: Float,
    val y: Float,
)

/**
 * The day's screen time split between the apps that used it, named around the ring.
 *
 * Each name sits at the angle of its own wedge rather than at a fixed spot, so the labels
 * follow the data instead of the other way round, and a wedge too thin to point at goes
 * unnamed rather than colliding with its neighbour.
 */
@Composable
internal fun AppUsageDonutChart(
    segments: List<AppUsageDonutSegment>,
    centerLabel: String,
    centerValue: String,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val labelStyle: TextStyle = MaterialTheme.typography.labelMedium.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 11.sp,
    )
    val centerLabelStyle: TextStyle = MaterialTheme.typography.labelMedium.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 13.sp,
    )
    val centerValueStyle: TextStyle = MaterialTheme.typography.titleSmall.copy(fontSize = 20.sp)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(ChartHeight),
    ) {
        val strokePx = RingStroke.toPx()
        val outerRadius = min(RingDiameter.toPx(), min(size.width, size.height)) / 2f
        val arcRadius = outerRadius - strokePx / 2f
        if (arcRadius <= 0f) return@Canvas

        val center = Offset(size.width / 2f, size.height / 2f)
        val arcTopLeft = Offset(center.x - arcRadius, center.y - arcRadius)
        val arcSize = Size(arcRadius * 2f, arcRadius * 2f)
        val edgePaddingPx = LabelEdgePadding.toPx()

        // Twelve o'clock, running clockwise, which is where the eye starts reading a ring.
        var startAngle = -90f
        val labels = mutableListOf<LabelPlacement>()

        segments.forEach { segment ->
            val sweep = segment.fraction.coerceIn(0f, 1f) * 360f
            if (sweep <= 0f) return@forEach

            val gap = if (sweep > WEDGE_GAP_DEGREES * 2f) WEDGE_GAP_DEGREES else 0f
            drawArc(
                color = segment.color,
                startAngle = startAngle + gap / 2f,
                sweepAngle = sweep - gap,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Butt),
            )

            if (segment.fraction >= MIN_LABELLED_FRACTION) {
                val midRadians = Math.toRadians((startAngle + sweep / 2f).toDouble())
                val labelRadius = outerRadius + LabelGap.toPx()
                val anchorX = center.x + cos(midRadians).toFloat() * labelRadius
                val anchorY = center.y + sin(midRadians).toFloat() * labelRadius
                val onLeft = cos(midRadians) < 0.0

                // A name may only use the gutter between the ring and the nearest edge of the
                // chart, measured at its own height rather than at its anchor: a name level
                // with the widest part of the ring gets a narrow column, one sitting above
                // the ring gets a wide one. Anything longer wraps to a second line instead
                // of running back over the ring it is meant to name.
                val singleLine = textMeasurer.measure(text = segment.label, style = labelStyle)
                val ringHalfWidth = ringHalfWidthAt(
                    centerY = center.y,
                    top = anchorY - singleLine.size.height / 2f,
                    height = singleLine.size.height.toFloat(),
                    radius = outerRadius,
                )
                // A wedge at the very top or bottom has clear air above it, so its name is
                // centred over the wedge itself instead of being shouldered off to one side.
                val clearsRing = ringHalfWidth == 0f
                val ringEdge = ringHalfWidth + LabelGap.toPx()
                val gutter = if (onLeft) center.x - ringEdge else size.width - center.x - ringEdge
                val maxLabelWidth = when {
                    clearsRing -> size.width - edgePaddingPx * 2f
                    else -> (gutter - edgePaddingPx).coerceAtLeast(MinLabelWidth.toPx())
                }

                val layout = textMeasurer.measure(
                    text = segment.label,
                    style = labelStyle.copy(
                        textAlign = when {
                            clearsRing -> TextAlign.Center
                            onLeft -> TextAlign.End
                            else -> TextAlign.Start
                        },
                    ),
                    maxLines = MAX_LABEL_LINES,
                    overflow = TextOverflow.Ellipsis,
                    constraints = Constraints(maxWidth = maxLabelWidth.toInt()),
                )
                // Names on the left of the ring grow outwards from their anchor, names on
                // the right grow inwards, so neither runs off the edge of the card.
                val left = when {
                    clearsRing -> anchorX - layout.size.width / 2f
                    onLeft -> anchorX - layout.size.width
                    else -> anchorX
                }

                labels += LabelPlacement(
                    layout = layout,
                    onLeft = onLeft,
                    x = left,
                    y = anchorY - layout.size.height / 2f,
                )
            }

            startAngle += sweep
        }

        // Two near-identical slices sit almost on top of each other, so each column of names
        // is fanned out afterwards rather than trusted to the geometry.
        val verticalGapPx = LabelVerticalGap.toPx()
        labels.groupBy { it.onLeft }.forEach { (_, column) ->
            column.spacedApart(verticalGapPx, size.height).forEach { placed ->
                // Fanning a label out may have slid it alongside a fatter part of the ring,
                // so the clearance is re-checked at the height it actually ended up on.
                val ringHalfWidth = ringHalfWidthAt(
                    centerY = center.y,
                    top = placed.y,
                    height = placed.layout.size.height.toFloat(),
                    radius = outerRadius,
                )
                val ringEdge = ringHalfWidth + LabelGap.toPx()
                val minLeft = edgePaddingPx
                val maxLeft = (size.width - edgePaddingPx - placed.layout.size.width)
                    .coerceAtLeast(minLeft)
                val x = when {
                    // Still clear of the ring, so it may stay centred over its own wedge.
                    ringHalfWidth == 0f -> placed.x
                    placed.onLeft -> placed.x.coerceAtMost(center.x - ringEdge - placed.layout.size.width)
                    else -> placed.x.coerceAtLeast(center.x + ringEdge)
                }

                drawText(
                    textLayoutResult = placed.layout,
                    topLeft = Offset(x.coerceIn(minLeft, maxLeft), placed.y),
                )
            }
        }

        val labelLayout = textMeasurer.measure(text = centerLabel, style = centerLabelStyle)
        val valueLayout = textMeasurer.measure(text = centerValue, style = centerValueStyle)
        val gapPx = CenterTextGap.toPx()
        val stackHeight = labelLayout.size.height + gapPx + valueLayout.size.height
        val stackTop = center.y - stackHeight / 2f

        drawText(
            textLayoutResult = labelLayout,
            topLeft = Offset(center.x - labelLayout.size.width / 2f, stackTop),
        )
        drawText(
            textLayoutResult = valueLayout,
            topLeft = Offset(
                x = center.x - valueLayout.size.width / 2f,
                y = stackTop + labelLayout.size.height + gapPx,
            ),
        )
    }
}

/**
 * How far the ring reaches sideways from its centre line at the band of heights a label
 * occupies — zero once the label clears the ring entirely, so names above or below the
 * chart may use its full width while names level with it are held out in the gutters.
 */
private fun ringHalfWidthAt(
    centerY: Float,
    top: Float,
    height: Float,
    radius: Float,
): Float {
    val bottom = top + height
    val distance = when {
        centerY in top..bottom -> 0f
        else -> min(abs(top - centerY), abs(bottom - centerY))
    }
    return if (distance >= radius) 0f else sqrt(radius * radius - distance * distance)
}

/**
 * Nudges a column of labels apart until none of them touch, keeping the order the ring gave
 * them. Names are pushed down first, then the whole column is pulled back up if it has run
 * past the bottom of the chart.
 */
private fun List<LabelPlacement>.spacedApart(
    gapPx: Float,
    canvasHeight: Float,
): List<LabelPlacement> {
    if (size < 2) return this

    val placed = sortedBy { it.y }.toMutableList()
    for (i in 1..placed.lastIndex) {
        val previous = placed[i - 1]
        val minTop = previous.y + previous.layout.size.height + gapPx
        if (placed[i].y < minTop) placed[i] = placed[i].copy(y = minTop)
    }

    val last = placed.last()
    if (last.y + last.layout.size.height > canvasHeight) {
        placed[placed.lastIndex] = last.copy(y = canvasHeight - last.layout.size.height)
        for (i in placed.lastIndex - 1 downTo 0) {
            val maxTop = placed[i + 1].y - gapPx - placed[i].layout.size.height
            if (placed[i].y > maxTop) placed[i] = placed[i].copy(y = maxTop)
        }
    }

    return placed.map { it.copy(y = it.y.coerceAtLeast(0f)) }
}
