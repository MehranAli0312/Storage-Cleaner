package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * The rules that decide whether the app has earned the right to speak today.
 *
 * This is the part that protects the install. A cleaner app has a real problem to report
 * most days, so left to the signal engine alone it would have a reason to interrupt every
 * evening — and the user would mute it inside a fortnight. These rules cost the app the
 * messages it could have sent, on purpose: one a day at most, nothing on a day the user
 * already came by, and a cadence that slows itself when the messages stop landing.
 */
class FatigueGate(private val settings: NotificationSettings) {

    /**
     * The first rule that blocks today, or null when the run may continue to candidate
     * selection.
     *
     * Order matters only in what gets logged — any one of these is enough to stay quiet —
     * and it runs cheapest and most decisive first.
     */
    fun evaluate(state: NotificationState, nowMs: Long): SuppressionReason? = when {
        isInGrace(state, nowMs) -> SuppressionReason.GRACE
        isCapReached(state, nowMs) -> SuppressionReason.CAP
        openedAppToday(state, nowMs) -> SuppressionReason.APP_OPENED
        isBackedOff(state, nowMs) -> SuppressionReason.IGNORE_BACKOFF
        else -> null
    }

    /**
     * Candidates still allowed to be the one sent, in the order they were ranked.
     *
     * A candidate that went out inside the cooldown window is dropped rather than
     * de-prioritised, which is what produces variety without any randomness: the pool
     * rotates because the recent winners are simply not in it.
     */
    fun withinCooldown(
        ranked: List<ScoredCandidate>,
        state: NotificationState,
        nowMs: Long,
    ): List<ScoredCandidate> {
        val window = TimeUnit.DAYS.toMillis(settings.candidateCooldownDays.toLong())
        return ranked.filter { scored ->
            val lastSent = state.candidateLastSent[scored.candidate.id] ?: 0L
            lastSent <= 0L || nowMs - lastSent >= window
        }
    }

    /**
     * The ignore ladder after a notification the user did not tap.
     *
     * Reaching the pause threshold buys a long silence and then exactly one more attempt;
     * everything below it only slows the cadence. A tap resets both, which is handled where
     * the tap is recorded rather than here.
     */
    fun ignoreOutcome(currentIgnores: Int, nowMs: Long): IgnoreOutcome {
        val ignores = currentIgnores + 1
        val backoffUntil = if (ignores >= settings.ignoresToPause) {
            nowMs + TimeUnit.DAYS.toMillis(settings.pauseDays.toLong())
        } else {
            0L
        }
        return IgnoreOutcome(ignores = ignores, backoffUntil = backoffUntil)
    }

    /**
     * Nothing at all for the first two days, and not until a heavy scan has produced real
     * numbers.
     *
     * A message on day one built from an empty snapshot would either carry no figure or
     * carry a small one, and the first thing the app ever says is the worst place to be
     * unconvincing.
     */
    private fun isInGrace(state: NotificationState, nowMs: Long): Boolean {
        if (state.installedAt <= 0L) return true
        val graceEnds = state.installedAt + TimeUnit.HOURS.toMillis(settings.graceHours.toLong())
        return nowMs < graceEnds || state.lastHeavyScanAt <= 0L
    }

    private fun isCapReached(state: NotificationState, nowMs: Long): Boolean {
        val sentToday = state.recentSends.count { it.atMs.isSameDayAs(nowMs) }
        return sentToday >= settings.dailyCap
    }

    private fun openedAppToday(state: NotificationState, nowMs: Long): Boolean =
        state.lastAppOpenAt > 0L && state.lastAppOpenAt.isSameDayAs(nowMs)

    /**
     * Either inside the long pause, or past the point where the cadence has been cut to a
     * couple of messages a week.
     */
    private fun isBackedOff(state: NotificationState, nowMs: Long): Boolean {
        if (state.backoffUntil > nowMs) return true
        if (state.consecutiveIgnores < settings.ignoresToSlow) return false

        val weekAgo = nowMs - TimeUnit.DAYS.toMillis(DAYS_PER_WEEK)
        val sentThisWeek = state.recentSends.count { it.atMs >= weekAgo }
        return sentThisWeek >= settings.slowSendsPerWeek
    }

    private fun Long.isSameDayAs(other: Long): Boolean {
        if (this <= 0L) return false
        val a = Calendar.getInstance().apply { timeInMillis = this@isSameDayAs }
        val b = Calendar.getInstance().apply { timeInMillis = other }
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }

    private companion object {

        const val DAYS_PER_WEEK = 7L
    }
}

/** What one unanswered notification does to the ladder. */
data class IgnoreOutcome(
    val ignores: Int,
    val backoffUntil: Long,
)
