package com.phone.cleaner.junk.remover.storage.boost.util.usage

/** A single screen on/off transition reported by `UsageEvents`. */
data class ScreenMarker(
    val timestampMs: Long,
    val interactive: Boolean,
)

/**
 * Pairs screen on/off markers into sessions.
 *
 * `queryEvents` only returns markers inside the requested window, so the state the screen
 * was already in when the window opened is unknown. When the very first marker is an "off"
 * marker the screen must have been on since the window started, which is the only
 * assumption made here — everything else is derived from real transitions.
 */
object ScreenSessionCalculator {

    fun toSessions(
        markers: List<ScreenMarker>,
        rangeStartMs: Long,
        rangeEndMs: Long,
    ): List<UsageInterval> {
        if (rangeEndMs <= rangeStartMs) return emptyList()

        val sessions = mutableListOf<UsageInterval>()
        var openStartMs: Long? = null
        var isFirstMarker = true

        markers.sortedBy { it.timestampMs }.forEach { marker ->
            val timestampMs = marker.timestampMs.coerceIn(rangeStartMs, rangeEndMs)
            if (marker.interactive) {
                if (openStartMs == null) openStartMs = timestampMs
            } else {
                if (openStartMs == null && isFirstMarker) openStartMs = rangeStartMs
                openStartMs?.let { startMs -> sessions.addSession(startMs, timestampMs) }
                openStartMs = null
            }
            isFirstMarker = false
        }

        openStartMs?.let { startMs -> sessions.addSession(startMs, rangeEndMs) }

        return sessions
    }

    fun totalDurationMs(sessions: List<UsageInterval>): Long =
        sessions.sumOf { it.durationMs }

    /**
     * Fraction of every hour of the day covered by [sessions], as 24 values in `0f..1f`.
     * Slices falling outside the day are ignored.
     */
    fun hourlyFractions(sessions: List<UsageInterval>, dayStartMs: Long): List<Float> =
        hourlyDurationsMs(sessions, dayStartMs).map { durationMs ->
            (durationMs.toFloat() / HOUR_MS).coerceIn(0f, 1f)
        }

    /**
     * Milliseconds of every hour of the day covered by [sessions], as 24 values.
     * Slices falling outside the day are ignored.
     */
    fun hourlyDurationsMs(sessions: List<UsageInterval>, dayStartMs: Long): List<Long> {
        val bucketsMs = LongArray(HOURS_PER_DAY)

        sessions.forEach { session ->
            var cursorMs = session.startMs
            while (cursorMs < session.endMs) {
                val hour = ((cursorMs - dayStartMs) / HOUR_MS).toInt()
                if (hour >= HOURS_PER_DAY) break
                if (hour < 0) {
                    cursorMs = dayStartMs
                    continue
                }
                val hourEndMs = dayStartMs + (hour + 1) * HOUR_MS
                val sliceEndMs = minOf(session.endMs, hourEndMs)
                bucketsMs[hour] += sliceEndMs - cursorMs
                cursorMs = sliceEndMs
            }
        }

        return bucketsMs.toList()
    }

    private fun MutableList<UsageInterval>.addSession(startMs: Long, endMs: Long) {
        if (endMs > startMs) add(UsageInterval(startMs, endMs))
    }
}
