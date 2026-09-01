package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import kotlin.math.min

/**
 * One candidate that has cleared its threshold, with the reading that got it there.
 *
 * [reading] travels with the score because the copy is written from it: the notification
 * says the number, and the screen it opens shows the same number.
 */
data class ScoredCandidate(
    val candidate: NotificationCandidate,
    val reading: SignalReading,
    val score: Double,
)

/**
 * Ranks tonight's candidates and picks the one worth interrupting for.
 *
 * The rule is deliberately blunt: how far past its threshold a signal is, weighted by how
 * much that kind of problem matters, highest wins. The cap is the interesting part — a
 * device with one freakishly large number would otherwise send the same message for
 * months, because nothing else could ever out-score it.
 */
class CandidateScorer(private val settings: NotificationSettings) {

    /**
     * Every candidate whose signal is present and past its threshold, best first.
     *
     * A candidate with no reading is absent rather than zero: the collectors leave out
     * anything the device declined to measure, and a missing measurement is not evidence
     * that the problem is gone.
     */
    fun rank(
        snapshot: SignalSnapshot,
        boosts: Map<NotificationCandidate, Double> = emptyMap(),
    ): List<ScoredCandidate> = NotificationCandidate.entries
        .mapNotNull { candidate ->
            // Retired from Remote Config: out of the pool the same day, without a release.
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

    /**
     * How many times past the threshold the reading is, capped.
     *
     * For a signal that is a problem as it falls the ratio is inverted, so 5% free with a
     * 15% threshold scores the same 3.0 that 1.5 GB of junk does against a 500 MB one —
     * the two are then comparable, which is the whole point of scoring them together.
     */
    private fun severity(
        candidate: NotificationCandidate,
        value: Double,
        threshold: Double,
    ): Double {
        if (threshold <= 0.0) return 0.0
        val ratio = when (candidate.direction) {
            ThresholdDirection.ABOVE -> value / threshold
            // A reading of zero free space is as bad as it gets, and dividing by it would
            // be infinite rather than merely maximal.
            ThresholdDirection.BELOW -> if (value <= 0.0) settings.scoreCap else threshold / value
        }
        return min(ratio, settings.scoreCap)
    }
}
