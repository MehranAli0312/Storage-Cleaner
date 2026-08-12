package com.example.alldoccompose.ui.screens.internetspeed.data

import androidx.compose.ui.graphics.Color

internal val speedGaugeScale = listOf(0f, 5f, 10f, 50f, 100f, 250f, 500f, 750f, 1000f)
internal val speedGaugeLabels = listOf("0", "5", "10", "50", "100", "250", "500", "750", "1k")

internal val speedGaugePremiumStart = Color(0xFF8A7BFF)
internal val speedGaugePremiumCenter = Color(0xFF41D1FF)
internal val speedGaugePremiumEnd = Color(0xFF27F7C6)

internal fun speedToAngle(speedMbps: Float): Float {
    val clamped = speedMbps.coerceIn(0f, 1000f)
    val segmentCount = speedGaugeScale.lastIndex
    for (index in 0 until segmentCount) {
        val startValue = speedGaugeScale[index]
        val endValue = speedGaugeScale[index + 1]
        if (clamped <= endValue) {
            val fraction = if (endValue == startValue) {
                0f
            } else {
                (clamped - startValue) / (endValue - startValue)
            }
            val startAngle = 180f - (index * 180f / segmentCount)
            val endAngle = 180f - ((index + 1) * 180f / segmentCount)
            return startAngle - fraction * (startAngle - endAngle)
        }
    }
    return 0f
}
