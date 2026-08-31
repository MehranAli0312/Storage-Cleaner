package com.phone.cleaner.junk.remover.storage.boost.util.usage

/** A single app moving to or from the foreground, as reported by `UsageEvents`. */
data class AppMarker(
    val packageName: String,
    val timestampMs: Long,
    val foreground: Boolean,
)

/**
 * Pairs per-app foreground markers into sessions.
 *
 * Unlike [ScreenSessionCalculator], a leading "moved to background" marker is discarded
 * rather than read as a session that has been running since the window opened. Only one
 * app can actually have been in front at that moment, but several can each report a
 * leading background marker, and crediting every one of them would count the same minutes
 * more than once. Losing the fragment before an app's first resume under-reports slightly,
 * which is the safe direction.
 */
object AppSessionCalculator {

    fun toSessions(
        markers: List<AppMarker>,
        rangeStartMs: Long,
        rangeEndMs: Long,
    ): Map<String, List<UsageInterval>> {
        if (rangeEndMs <= rangeStartMs) return emptyMap()

        return markers
            .groupBy { it.packageName }
            .mapValues { (_, packageMarkers) ->
                sessionsFor(packageMarkers, rangeStartMs, rangeEndMs)
            }
            .filterValues { it.isNotEmpty() }
    }

    /** Total time [sessions] cover inside `[startMs, endMs)`. */
    fun durationWithin(sessions: List<UsageInterval>, startMs: Long, endMs: Long): Long =
        sessions.sumOf { session ->
            (minOf(session.endMs, endMs) - maxOf(session.startMs, startMs)).coerceAtLeast(0L)
        }

    private fun sessionsFor(
        markers: List<AppMarker>,
        rangeStartMs: Long,
        rangeEndMs: Long,
    ): List<UsageInterval> {
        val sessions = mutableListOf<UsageInterval>()
        var openStartMs: Long? = null

        markers.sortedBy { it.timestampMs }.forEach { marker ->
            val timestampMs = marker.timestampMs.coerceIn(rangeStartMs, rangeEndMs)
            if (marker.foreground) {
                if (openStartMs == null) openStartMs = timestampMs
            } else {
                openStartMs?.let { startMs -> sessions.addSession(startMs, timestampMs) }
                openStartMs = null
            }
        }

        // An app still in front when the window closes ran until then.
        openStartMs?.let { startMs -> sessions.addSession(startMs, rangeEndMs) }

        return sessions
    }

    private fun MutableList<UsageInterval>.addSession(startMs: Long, endMs: Long) {
        if (endMs > startMs) add(UsageInterval(startMs, endMs))
    }
}
