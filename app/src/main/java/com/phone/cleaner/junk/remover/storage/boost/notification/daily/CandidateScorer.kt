package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import kotlin.math.min

data class ScoredCandidate(
    val candidate: NotificationCandidate,
    val reading: SignalReading,
    val score: Double,
)

class CandidateScorer(private val settings: NotificationSettings) {

    fun rank(
        snapshot: SignalSnapshot,
        boosts: Map<NotificationCandidate, Double> = emptyMap(),
    ): List<ScoredCandidate> = NotificationCandidate.entries
        .mapNotNull { candidate ->
            if (!settings.isEnabled(candidate)) return@mapNotNull null

            val reading = snapshot[candidate.signal] ?: return@mapNotNull null
            val threshold = settings.threshold(candidate)
            if (!crossesThreshold(candidate, reading.value, threshold)) return@mapNotNull null

            val weight = settings.weight(candidate) * (boosts[candidate] ?: 1.0)
            ScoredCandidate(
                candidate = candidate,
                reading = reading,
                score = severity(candidate, reading.value, threshold) * weight,
            )
        }
        .sortedByDescending { it.score }

    private fun crossesThreshold(
        candidate: NotificationCandidate,
        value: Double,
        threshold: Double,
    ): Boolean = when (candidate.direction) {
        ThresholdDirection.ABOVE -> value > threshold
        ThresholdDirection.BELOW -> value < threshold
    }

    private fun severity(
        candidate: NotificationCandidate,
        value: Double,
        threshold: Double,
    ): Double {
        if (threshold <= 0.0) return 0.0
        val ratio = when (candidate.direction) {
            ThresholdDirection.ABOVE -> value / threshold
            ThresholdDirection.BELOW -> if (value <= 0.0) settings.scoreCap else threshold / value
        }
        return min(ratio, settings.scoreCap)
    }
}
