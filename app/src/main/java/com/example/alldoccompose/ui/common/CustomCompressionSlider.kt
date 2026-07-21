package com.example.alldoccompose.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.ui.theme.InactiveInputDark
import kotlin.math.abs
import com.example.alldoccompose.ui.theme.AppSecondaryColor

@Composable
fun CustomCompressionSlider(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {

    val snapValues = listOf(10, 50, 90)



    Column(
        modifier = modifier.padding(horizontal = 20.dp)
    ) {

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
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

                val activeEnd = if (value == 80) {
                    size.width - thumbRadius
                } else {
                    thumbX
                }

                // inactive track
                drawLine(
                    color = AppSecondaryColor,
                    start = Offset(thumbRadius, centerY),
                    end = Offset(size.width - thumbRadius, centerY),
                    strokeWidth = 8.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // active track
                drawLine(
                    color = AppMainColor,
                    start = Offset(thumbRadius, centerY),
                    end = Offset(activeEnd, centerY),
                    strokeWidth = 8.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // tick marks
                snapValues.forEach {

                    drawCircle(
                        color = if (it <= value)
                            Color.White
                        else
                            InactiveInputDark,
                        radius = 4.dp.toPx(),
                        center = Offset(valueToX(it), centerY)
                    )
                }

                // thumb
                drawCircle(
                    color = Color.White,
                    radius = 6.dp.toPx(),
                    center = Offset(thumbX, centerY)
                )
                drawCircle(
                    color = AppMainColor,
                    radius = 6.dp.toPx(),
                    center = Offset(thumbX, centerY),
                    style = Stroke(width = 6.dp.toPx())
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            snapValues.forEach {

                Text(
                    text = "$it",
                    color =
                        if (value == it)
                            AppMainColor
                        else
                            Color.Gray,
                    fontWeight =
                        if (value == it)
                            FontWeight.Bold
                        else
                            FontWeight.Normal
                )
            }
        }
    }
}