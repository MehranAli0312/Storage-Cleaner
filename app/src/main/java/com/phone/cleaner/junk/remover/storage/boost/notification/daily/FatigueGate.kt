package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import java.util.Calendar
import java.util.concurrent.TimeUnit

class FatigueGate(private val settings: NotificationSettings) {

    fun evaluate(state: NotificationState, nowMs: Long): SuppressionReason? = when {
        isInGrace(state, nowMs) -> SuppressionReason.GRACE
        isCapReached(state, nowMs) -> SuppressionReason.CAP
        openedAppToday(state, nowMs) -> SuppressionReason.APP_OPENED
        isBackedOff(state, nowMs) -> SuppressionReason.IGNORE_BACKOFF
        else -> null
    }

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

    fun ignoreOutcome(currentIgnores: Int, nowMs: Long): IgnoreOutcome {
        val ignores = currentIgnores + 1
        val backoffUntil = if (ignores >= settings.ignoresToPause) {
            nowMs + TimeUnit.DAYS.toMillis(settings.pauseDays.toLong())
        } else {
            0L
        }
        return IgnoreOutcome(ignores = ignores, backoffUntil = backoffUntil)
    }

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

data class IgnoreOutcome(
    val ignores: Int,
    val backoffUntil: Long,
)
