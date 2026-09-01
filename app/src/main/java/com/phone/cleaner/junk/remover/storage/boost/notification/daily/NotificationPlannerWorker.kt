package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.WorkerParameters
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * One evening's decision, and the enqueue of the next one.
 *
 * The self-reschedule at the end is the whole reason this is a one-time request rather than
 * a periodic one: a periodic request cannot be pinned to a time of day, and every run
 * recomputing its own successor is what keeps the slot where the user expects it while
 * still letting the personal-timing rules move it.
 *
 * The reschedule is in a `finally`, so a run that fails to reach the storage volume or
 * throws inside a collector still leaves tomorrow's run scheduled. A chain that drops a
 * link is a system that silently stops, which is the failure mode hardest to notice in
 * production.
 */
class NotificationPlannerWorker(
    context: Context,
    parameters: WorkerParameters,
) : CoroutineWorker(context, parameters), KoinComponent {

    private val stateStore: NotificationStateStore by inject()
    private val planner: NotificationPlanner by inject()
    private val poster: CleanerNotificationPoster by inject()
    private val scheduler: NotificationScheduler by inject()

    override suspend fun doWork(): Result {
        val shouldReschedule = inputData.getBoolean(INPUT_RESCHEDULE, true)
        try {
            run()
        } catch (_: Exception) {
            // Reported through the suppression logs rather than by retrying: a failed run
            // is one evening, and a retry would land at an hour nobody chose.
        } finally {
            if (shouldReschedule) {
                runCatching { scheduler.schedulePlanner(ExistingWorkPolicy.REPLACE) }
            }
        }
        return Result.success()
    }

    private suspend fun run() {
        val gate = poster.canPost()
        if (gate != PostOutcome.POSTED) {
            // Consent withdrawn or the permission revoked since this was scheduled: stop
            // the chain here instead of waking up daily to be refused.
            scheduler.cancel()
            return
        }

        val nowMs = System.currentTimeMillis()
        val settings = NotificationSettings.resolve()
        stateStore.ensureInstalledAt(nowMs)

        // A notification posted last run that was never tapped counts as ignored now,
        // before this run decides anything — the ladder has to reflect it tonight.
        val state = settleOutstandingIgnore(stateStore.read(), settings, nowMs)

        if (isContextTrigger() && !isStoragePressed(state, settings, nowMs)) return

        val run = planner.plan(state, settings, nowMs)

        // Advances are recorded only once the run has actually done what it decided to.
        // Writing them first would let a post the platform refuses still consume a rung of
        // the win-back ladder or a week's report.
        when (val decision = run.decision) {
            is PlannerDecision.Suppress -> {
                applyLifecycleAdvance(run.lifecycle)
                report(decision.reason)
            }

            is PlannerDecision.Post -> {
                if (post(decision.plan, state, run, nowMs)) {
                    applyLifecycleAdvance(run.lifecycle)
                }
            }
        }
    }

    /**
     * Whether the device is short enough on space to justify a run the clock did not ask
     * for.
     *
     * The charging trigger only earns its interruption when there is something to say about
     * the moment the phone was plugged in; without the pressure check it would just be a
     * second chance at the same daily message.
     */
    private fun isStoragePressed(
        state: NotificationState,
        settings: NotificationSettings,
        nowMs: Long,
    ): Boolean {
        val freePercent = SignalSnapshot.fromJson(state.snapshotJson)[SignalType.FREE_STORAGE_PERCENT]
            ?.takeIf { it.isFresh(nowMs, FRESH_PRESSURE_DAYS) }?.count ?: return false
        return freePercent < settings.contextTriggerFreePercent
    }

    /** Returns whether the notification actually reached the shade. */
    private suspend fun post(
        plan: NotificationPlan,
        state: NotificationState,
        run: PlannedRun,
        nowMs: Long,
    ): Boolean {
        if (poster.post(plan) != PostOutcome.POSTED) return false

        stateStore.recordSent(
            candidateId = plan.candidateId,
            nowMs = nowMs,
            isReward = plan.isReward,
            recentSends = state.recentSends,
            candidateLastSent = state.candidateLastSent + (plan.candidateId to nowMs),
        )
        NotificationAnalytics.shown(
            plan = plan,
            slotHour = inputData.getInt(INPUT_SLOT_HOUR, UNKNOWN_SLOT_HOUR),
            daysSinceInstall = run.daysSinceInstall,
        )
        return true
    }

    /**
     * Turns last run's unanswered notification into a step on the ignore ladder.
     *
     * Counted here rather than at post time because "ignored" is only knowable once the
     * chance to tap has passed, and the next scheduled run is the first moment that is
     * true.
     */
    private suspend fun settleOutstandingIgnore(
        state: NotificationState,
        settings: NotificationSettings,
        nowMs: Long,
    ): NotificationState {
        if (!state.awaitingTap) return state

        val outcome = FatigueGate(settings).ignoreOutcome(state.consecutiveIgnores, nowMs)
        stateStore.recordIgnore(outcome.ignores, outcome.backoffUntil)
        return state.copy(
            consecutiveIgnores = outcome.ignores,
            awaitingTap = false,
            backoffUntil = outcome.backoffUntil,
        )
    }

    /** Records every stage that moved on, whether or not it had anything to send. */
    private suspend fun applyLifecycleAdvance(selections: List<LifecycleSelection>) {
        selections.forEach { selection ->
            selection.firstWeekStep?.let { stateStore.recordFirstWeekStep(it) }
            selection.winbackStage?.let { stage ->
                stateStore.recordWinbackStage(stage, selection.winbackExhausted)
            }
            selection.weeklyReportAt?.let { at ->
                stateStore.recordWeeklyReport(at, stateStore.read().lifetimeFreedBytes)
            }
        }
    }

    /**
     * Nothing crossed a threshold is a different fact from a rule choosing silence, so the
     * two are logged as different events.
     */
    private fun report(reason: SuppressionReason) {
        if (reason == SuppressionReason.NO_SIGNAL) {
            NotificationAnalytics.skipped()
        } else {
            NotificationAnalytics.suppressed(reason)
        }
    }

    private fun isContextTrigger(): Boolean = inputData.getBoolean(INPUT_CONTEXT_TRIGGER, false)

    companion object {

        const val INPUT_SLOT_HOUR = "slot_hour"
        const val INPUT_RESCHEDULE = "reschedule"
        const val INPUT_CONTEXT_TRIGGER = "context_trigger"

        /** A run the clock did not schedule reports no hour rather than a made-up one. */
        private const val UNKNOWN_SLOT_HOUR = -1

        /** The pressure check will not act on a storage reading older than this. */
        private const val FRESH_PRESSURE_DAYS = 1
    }
}
