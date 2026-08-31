package com.phone.cleaner.junk.remover.storage.boost.util

data class SpeedDisplay(
    val value: String,
    val unit: String,
)

fun Float.toSpeedDisplay(): SpeedDisplay = when {
    this >= 1000f -> SpeedDisplay(
        value = String.format("%.2f", this / 1000f),
        unit = "Gbps",
    )

    this > 0f && this < 1f -> SpeedDisplay(
        value = String.format("%.0f", this * 1000f),
        unit = "Kbps",
    )

    else -> SpeedDisplay(
        value = String.format("%.1f", this),
        unit = "Mbps",
    )
}

fun speedMetricDisplay(
    speedMbps: Float?,
    liveSpeedMbps: Float?,
    isWaitingForPhase: Boolean,
): SpeedDisplay {
    if (isWaitingForPhase) return SpeedDisplay("--", "")

    val displaySpeed = speedMbps ?: liveSpeedMbps ?: return SpeedDisplay("--", "")
    return displaySpeed.toSpeedDisplay()
}
