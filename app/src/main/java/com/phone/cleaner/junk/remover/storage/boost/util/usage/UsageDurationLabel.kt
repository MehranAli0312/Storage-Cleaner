package com.phone.cleaner.junk.remover.storage.boost.util.usage

sealed interface UsageDurationLabel {

    data object None : UsageDurationLabel

    data object LessThanAMinute : UsageDurationLabel

    data class Minutes(val minutes: Int) : UsageDurationLabel

    data class HoursMinutes(val hours: Int, val minutes: Int) : UsageDurationLabel
}

fun Long.toUsageDurationLabel(): UsageDurationLabel = when {
    this <= 0L -> UsageDurationLabel.None
    this < MINUTE_MS -> UsageDurationLabel.LessThanAMinute
    this < HOUR_MS -> UsageDurationLabel.Minutes((this / MINUTE_MS).toInt())
    else -> UsageDurationLabel.HoursMinutes(
        hours = (this / HOUR_MS).toInt(),
        minutes = ((this % HOUR_MS) / MINUTE_MS).toInt(),
    )
}
