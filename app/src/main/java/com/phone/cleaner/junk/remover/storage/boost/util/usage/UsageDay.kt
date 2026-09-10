package com.phone.cleaner.junk.remover.storage.boost.util.usage

import java.util.Calendar
import java.util.TimeZone

data class UsageDay(
    val startMs: Long,
    val endMs: Long,
) {
    fun queryEndMs(nowMs: Long): Long = minOf(endMs, nowMs)
}

object UsageDayFactory {

    fun dayContaining(
        timeMs: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): UsageDay {
        val calendar = startOfDayCalendar(timeMs, timeZone)
        val startMs = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        return UsageDay(startMs = startMs, endMs = calendar.timeInMillis)
    }

    fun shifted(
        day: UsageDay,
        dayOffset: Int,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): UsageDay {
        val calendar = startOfDayCalendar(day.startMs, timeZone)
        calendar.add(Calendar.DAY_OF_YEAR, dayOffset)
        return dayContaining(calendar.timeInMillis, timeZone)
    }

    fun canMoveForward(
        day: UsageDay,
        nowMs: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Boolean = shifted(day, dayOffset = 1, timeZone = timeZone).startMs <= nowMs

    private fun startOfDayCalendar(timeMs: Long, timeZone: TimeZone): Calendar =
        Calendar.getInstance(timeZone).apply {
            timeInMillis = timeMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
}
