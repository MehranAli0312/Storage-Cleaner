package com.phone.cleaner.junk.remover.storage.boost.ui.screens.internetspeed.data

import androidx.compose.ui.graphics.Color

internal val speedGaugeScale = listOf(0f, 5f, 10f, 50f, 100f, 250f, 500f, 750f, 1000f)
internal val speedGaugeLabels = listOf("0", "5", "10", "50", "100", "250", "500", "750", "1k")

/** Dial geometry, in Compose sweep degrees (0° = 3 o'clock, positive = clockwise). */
internal const val SPEED_GAUGE_START_ANGLE = 138f
internal const val SPEED_GAUGE_SWEEP = 252f

internal val speedGaugeArcTail = Color(0xFF1D4ED8)
internal val speedGaugeArcHead = Color(0xFF3B82F6)
internal val speedGaugeInnerRing = Color(0xFFCBDDFB)
internal val speedGaugeLabelColor = Color(0xFF3B82F6)

/**
 * Position of [speedMbps] along the dial, from 0 at the tail to 1 at the head.
 *
 * The scale is piecewise: each pair of neighbouring [speedGaugeScale] values occupies an equal
 * slice of the arc, so the crowded low end stays readable while the dial still reaches 1 Gbps.
 */
internal fun speedToGaugeFraction(speedMbps: Float): Float {
    val clamped = speedMbps.coerceIn(0f, speedGaugeScale.last())
    val segmentCount = speedGaugeScale.lastIndex
    for (index in 0 until segmentCount) {
        val startValue = speedGaugeScale[index]
        val endValue = speedGaugeScale[index + 1]
        if (clamped <= endValue) {
            val withinSegment = if (endValue == startValue) {
                0f
            } else {
                (clamped - startValue) / (endValue - startValue)
            }
            return (index + withinSegment) / segmentCount
        }
    }
    return 1f
}

/** Sweep angle, in Compose degrees, for a position between 0 and 1 along the dial. */
internal fun gaugeAngleAt(fraction: Float): Float =
    SPEED_GAUGE_START_ANGLE + fraction.coerceIn(0f, 1f) * SPEED_GAUGE_SWEEP
