package com.phone.cleaner.junk.remover.storage.boost.util.usage

import java.util.Calendar
import java.util.TimeZone

/** The seven days of one week, Sunday first, as the weekly charts lay them out. */
data class UsageWeek(
    val days: List<UsageDay>,
) {
    val startMs: Long get() = days.first().startMs
    val endMs: Long get() = days.last().endMs

    /** Usage can only be queried up to [nowMs]; days still ahead hold nothing. */
    fun queryEndMs(nowMs: Long): Long = minOf(endMs, nowMs)
}

object UsageWeekFactory {

    /**
     * The Sunday-to-Saturday week [day] falls in.
     *
     * The first day is pinned to Sunday instead of taken from the locale, so the seven
     * labels under the chart always read in the order the design draws them.
     */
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
