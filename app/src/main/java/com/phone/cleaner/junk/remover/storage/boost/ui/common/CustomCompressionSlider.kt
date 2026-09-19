package com.phone.cleaner.junk.remover.storage.boost.ui.common

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppSecondaryColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import kotlin.math.abs

private data class CompressionLevel(
    @param:StringRes @get:StringRes val titleRes: Int,
    val percentLabel: String,
    val sliderValue: Int,
)

private val CompressionLevels = listOf(
    CompressionLevel(R.string.low, "15", 10),
    CompressionLevel(R.string.medium, "50", 50),
    CompressionLevel(R.string.high, "80", 90),
)

private const val SELECTION_ANIM_MILLIS = 280

@Composable
fun CustomCompressionSlider(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {

    val snapValues = CompressionLevels.map { it.sliderValue }
    val selectionSpec = tween<Float>(SELECTION_ANIM_MILLIS, easing = FastOutSlowInEasing)

    val animatedValue by animateFloatAsState(
        targetValue = value.toFloat(),
        animationSpec = selectionSpec,
        label = "compressionValue",
    )
    val maxTrackFraction by animateFloatAsState(
        targetValue = if (value == snapValues.last()) 1f else 0f,
        animationSpec = selectionSpec,
        label = "compressionTrackEnd",
    )

    LtrLayout {
        Column(modifier = modifier) {

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
            ) {

                val widthPx = constraints.maxWidth.toFloat()
                val density = LocalDensity.current

                val thumbRadius = with(density) { 10.dp.toPx() }

                fun valueToX(v: Float): Float {
                    return thumbRadius +
                            ((v - 1f) / 99f) * (widthPx - thumbRadius * 2)
                }

                fun xToNearestValue(x: Float): Int {

                    val positions = snapValues.associateWith {
                        valueToX(it.toFloat())
                    }

                    return positions.minBy {
                        abs(it.value - x)
                    }.key
                }

                val thumbX = valueToX(animatedValue)
                val trackInactive = AppMainColor.copy(alpha = 0.3f)
                val trackActive = Brush.horizontalGradient(
                    colors = listOf(AppMainColor, AppSecondaryColor),
                )

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(enabled) {

                            if (!enabled) return@pointerInput

                            detectDragGestures(
                                onDragStart = {
                                    onValueChange(xToNearestValue(it.x))
                                },
                                onDrag = { change, _ ->
                                    onValueChange(
                                        xToNearestValue(change.position.x)
                                    )
                                }
                            )
                        }
                ) {

                    val centerY = size.height / 2

                    val activeEnd = lerp(
                        thumbX,
                        size.width - thumbRadius,
                        maxTrackFraction,
                    )

                    drawLine(
                        color = trackInactive,
                        start = Offset(thumbRadius, centerY),
                        end = Offset(size.width - thumbRadius, centerY),
                        strokeWidth = 5.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    drawLine(
                        brush = trackActive,
                        start = Offset(thumbRadius, centerY),
                        end = Offset(activeEnd, centerY),
                        strokeWidth = 5.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    snapValues.forEach {
                        if (it < animatedValue) {
                            drawCircle(
                                color = Color.White,
                                radius = 2.dp.toPx(),
                                center = Offset(valueToX(it.toFloat()), centerY)
                            )
                        }
                    }

                    drawCircle(
                        color = Color.White,
                        radius = 10.dp.toPx(),
                        center = Offset(thumbX, centerY)
                    )
                    drawCircle(
                        color = AppMainColor,
                        radius = 7.dp.toPx(),
                        center = Offset(thumbX, centerY),
                        style = Stroke(width = 6.dp.toPx())
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CompressionLevels.forEach { level ->
                    CompressType(
                        type = stringResource(level.titleRes),
                        compressPercent = level.percentLabel,
                        selected = value == level.sliderValue,
                        enabled = enabled,
                        onClick = { onValueChange(level.sliderValue) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.CompressType(
    type: String,
    compressPercent: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val colorSpec = tween<Color>(SELECTION_ANIM_MILLIS, easing = FastOutSlowInEasing)

    val containerColor by animateColorAsState(
        targetValue = if (selected) colorScheme.primary else AppTheme.extendedColors.mutedBackground,
        animationSpec = colorSpec,
        label = "compressTypeContainer",
    )
    val titleColor by animateColorAsState(
        targetValue = if (selected) colorScheme.onPrimary else colorScheme.onBackground,
        animationSpec = colorSpec,
        label = "compressTypeTitle",
    )
    val percentColor by animateColorAsState(
        targetValue = if (selected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
        animationSpec = colorSpec,
        label = "compressTypePercent",
    )

    Column(
        modifier = Modifier
            .weight(1f)
            .bounceClick(enabled = enabled, onClick = onClick)
            .clip(RoundedCornerShape(5.dp))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            text = type,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelMedium.copy(
                color = titleColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
            ),
        )

        Text(
            text = stringResource(R.string.compress_level, compressPercent),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelSmall.copy(
                color = percentColor,
                fontWeight = FontWeight.Normal,
                fontSize = 10.sp,
            ),
        )
    }
}
