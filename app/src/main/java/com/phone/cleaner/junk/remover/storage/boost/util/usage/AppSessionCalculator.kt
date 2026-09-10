package com.phone.cleaner.junk.remover.storage.boost.util.usage

data class AppMarker(
    val packageName: String,
    val timestampMs: Long,
    val foreground: Boolean,
)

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

        openStartMs?.let { startMs -> sessions.addSession(startMs, rangeEndMs) }

        return sessions
    }

    private fun MutableList<UsageInterval>.addSession(startMs: Long, endMs: Long) {
        if (endMs > startMs) add(UsageInterval(startMs, endMs))
    }
}
