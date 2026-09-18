package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.WorkerParameters
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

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
        } finally {
            if (shouldReschedule) {
                // REPLACE would cancel this running worker, since it holds the same unique name.
                runCatching { scheduler.schedulePlanner(ExistingWorkPolicy.APPEND_OR_REPLACE) }
            }
        }
        return Result.success()
    }

    private suspend fun run() {
        val gate = poster.canPost()
        if (gate != PostOutcome.POSTED) {
            scheduler.cancel()
            return
        }

        val nowMs = System.currentTimeMillis()
        val settings = NotificationSettings.resolve()
        stateStore.ensureInstalledAt(nowMs)

        val state = settleOutstandingIgnore(stateStore.read(), settings, nowMs)

        if (isContextTrigger() && !isStoragePressed(state, settings, nowMs)) return

        val run = planner.plan(state, settings, nowMs)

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

    private fun isStoragePressed(
        state: NotificationState,
        settings: NotificationSettings,
        nowMs: Long,
    ): Boolean {
        val freePercent = SignalSnapshot.fromJson(state.snapshotJson)[SignalType.FREE_STORAGE_PERCENT]
            ?.takeIf { it.isFresh(nowMs, FRESH_PRESSURE_DAYS) }?.count ?: return false
        return freePercent < settings.contextTriggerFreePercent
    }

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

        private const val UNKNOWN_SLOT_HOUR = -1

        private const val FRESH_PRESSURE_DAYS = 1
    }
}
