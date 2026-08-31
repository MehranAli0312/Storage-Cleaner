package com.phone.cleaner.junk.remover.storage.boost.domain.models

import java.util.Calendar

/** Calendar month a data-usage report covers. */
enum class UsagePeriod {
    THIS_MONTH,
    LAST_MONTH,
}

/**
 * The window a period resolves to, plus the day boundaries inside it.
 *
 * [dayStarts] always spans the whole calendar month, so the chart draws every day of the
 * month even when the later ones have not happened yet — those simply read zero rather
 * than shortening the axis.
 */
data class UsageRange(
    val startMs: Long,
    val endMs: Long,
    val dayStarts: List<Long>,
) {
    val dayCount: Int get() = dayStarts.size
}

object UsageRangeFactory {

    fun rangeFor(period: UsagePeriod, nowMs: Long): UsageRange {
        val monthStart = startOfMonth(nowMs, monthOffset = if (period == UsagePeriod.THIS_MONTH) 0 else -1)

        val nextMonthStart = Calendar.getInstance().apply {
            timeInMillis = monthStart
            add(Calendar.MONTH, 1)
        }.timeInMillis

        val daysInMonth = Calendar.getInstance().apply {
            timeInMillis = monthStart
        }.getActualMaximum(Calendar.DAY_OF_MONTH)

        val dayStarts = (0 until daysInMonth).map { dayIndex ->
            Calendar.getInstance().apply {
                timeInMillis = monthStart
                add(Calendar.DAY_OF_MONTH, dayIndex)
            }.timeInMillis
        }

        return UsageRange(
            startMs = monthStart,
            // The current month has not finished, so it is measured only up to now.
            endMs = if (period == UsagePeriod.THIS_MONTH) nowMs else nextMonthStart - 1,
            dayStarts = dayStarts,
        )
    }

    private fun startOfMonth(nowMs: Long, monthOffset: Int): Long =
        Calendar.getInstance().apply {
            timeInMillis = nowMs
            add(Calendar.MONTH, monthOffset)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
}
