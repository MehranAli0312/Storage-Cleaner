package com.phone.cleaner.junk.remover.storage.boost.ui.common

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
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppSecondaryColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import kotlin.math.abs

@Composable
fun CustomCompressionSlider(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {

    val snapValues = listOf(10, 50, 90)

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

                fun valueToX(v: Int): Float {
                    return thumbRadius +
                            ((v - 1f) / 99f) * (widthPx - thumbRadius * 2)
                }

                fun xToNearestValue(x: Float): Int {

                    val positions = snapValues.associateWith {
                        valueToX(it)
                    }

                    return positions.minBy {
                        abs(it.value - x)
                    }.key
                }

                val thumbX = valueToX(value)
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

                    val activeEnd = if (value == 90) {
                        size.width - thumbRadius
                    } else {
                        thumbX
                    }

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
                        if (it < value) {
                            drawCircle(
                                color = Color.White,
                                radius = 2.dp.toPx(),
                                center = Offset(valueToX(it), centerY)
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
                CompressType(
                    type = stringResource(R.string.low),
                    compressPercent = "15",
                    selected = value == snapValues[0],
                )
                CompressType(
                    type = stringResource(R.string.medium),
                    compressPercent = "50",
                    selected = value == snapValues[1],
                )
                CompressType(
                    type = stringResource(R.string.high),
                    compressPercent = "80",
                    selected = value == snapValues[2],
                )
            }
        }
    }
}

@Composable
private fun RowScope.CompressType(
    type: String,
    compressPercent: String,
    selected: Boolean,
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(5.dp))
            .background(
                if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    AppTheme.extendedColors.mutedBackground
                },
            )
            .padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            text = type,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelMedium.copy(
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onBackground
                },
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
            ),
        )

        Text(
            text = stringResource(R.string.compress_level, compressPercent),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                fontWeight = FontWeight.Normal,
                fontSize = 10.sp,
            ),
        )
    }
}
