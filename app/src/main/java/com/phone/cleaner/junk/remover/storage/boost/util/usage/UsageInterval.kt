package com.phone.cleaner.junk.remover.storage.boost.util.usage

internal const val MINUTE_MS = 60_000L
internal const val HOUR_MS = 3_600_000L
internal const val HOURS_PER_DAY = 24
internal const val DAYS_PER_WEEK = 7

/** Half-open `[startMs, endMs)` slice of wall-clock time. */
data class UsageInterval(
    val startMs: Long,
    val endMs: Long,
) {
    val durationMs: Long get() = (endMs - startMs).coerceAtLeast(0L)
}
