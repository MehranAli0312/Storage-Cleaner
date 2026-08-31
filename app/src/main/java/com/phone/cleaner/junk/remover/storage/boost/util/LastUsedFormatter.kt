package com.phone.cleaner.junk.remover.storage.boost.util

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun formatLastUsedLabel(context: Context, lastUsedTimeMs: Long): String {
    if (lastUsedTimeMs <= 0L) {
        return context.getString(R.string.app_not_in_use)
    }

    val daysBetween = daysBetweenStartOfDay(lastUsedTimeMs)

    return when {
        daysBetween == 0 ->
            context.getString(R.string.app_last_used_today)

        daysBetween == 1 ->
            context.getString(R.string.app_last_used_yesterday)

        daysBetween in 2..6 ->
            context.getString(R.string.app_last_used_days_ago, daysBetween)

        daysBetween == 7 ->
            context.getString(R.string.app_last_used_one_week_ago)

        daysBetween in 8..13 ->
            context.getString(R.string.app_last_used_days_ago, daysBetween)

        else -> {
            val dateLabel = SimpleDateFormat("MMM dd", Locale.getDefault())
                .format(Date(lastUsedTimeMs))
            context.getString(R.string.app_last_used_on_date, dateLabel)
        }
    }
}

private fun daysBetweenStartOfDay(lastUsedTimeMs: Long, nowMs: Long = System.currentTimeMillis()): Int {
    val lastDay = startOfDay(lastUsedTimeMs)
    val today = startOfDay(nowMs)
    return ((today - lastDay) / DAY_MS).toInt().coerceAtLeast(0)
}

private fun startOfDay(timeMs: Long): Long {
    return Calendar.getInstance().apply {
        timeInMillis = timeMs
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private const val DAY_MS = 24L * 60L * 60L * 1000L
