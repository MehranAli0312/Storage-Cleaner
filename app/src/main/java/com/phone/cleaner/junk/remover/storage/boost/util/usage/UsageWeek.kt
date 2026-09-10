package com.phone.cleaner.junk.remover.storage.boost.util.usage

import java.util.Calendar
import java.util.TimeZone

data class UsageWeek(
    val days: List<UsageDay>,
) {
    val startMs: Long get() = days.first().startMs
    val endMs: Long get() = days.last().endMs

    fun queryEndMs(nowMs: Long): Long = minOf(endMs, nowMs)
}

object UsageWeekFactory {

    fun weekContaining(
        day: UsageDay,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): UsageWeek {
        val calendar = Calendar.getInstance(timeZone).apply { timeInMillis = day.startMs }
        val offsetFromSunday = calendar.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
        val sunday = UsageDayFactory.shifted(day, -offsetFromSunday, timeZone)

        return UsageWeek(
            days = (0 until DAYS_PER_WEEK).map { index ->
                UsageDayFactory.shifted(sunday, index, timeZone)
            },
        )
    }
}
