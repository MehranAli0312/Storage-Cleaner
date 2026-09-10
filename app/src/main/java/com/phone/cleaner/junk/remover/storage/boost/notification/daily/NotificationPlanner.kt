package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.Context
import java.util.concurrent.TimeUnit

data class PlannedRun(
    val decision: PlannerDecision,
    val snapshot: SignalSnapshot,
    val lifecycle: List<LifecycleSelection>,
    val daysSinceInstall: Int,
)

class NotificationPlanner(
    private val context: Context,
    private val stateStore: NotificationStateStore,
    private val cheapSignalCollector: CheapSignalCollector,
    private val slotCalculator: NotificationSlotCalculator,
) {

    suspend fun plan(
        state: NotificationState,
        settings: NotificationSettings,
        nowMs: Long,
    ): PlannedRun {
        val daysSinceInstall = daysSinceInstall(state, nowMs)

        if (settings.masterKill) {
            return suppressed(SuppressionReason.KILL_SWITCH, SignalSnapshot.EMPTY, daysSinceInstall)
        }
        if (slotCalculator.isQuietNow(nowMs, settings)) {
            return suppressed(SuppressionReason.QUIET_HOURS, SignalSnapshot.EMPTY, daysSinceInstall)
        }

        val fatigueGate = FatigueGate(settings)
        fatigueGate.evaluate(state, nowMs)?.let { reason ->
            return suppressed(reason, SignalSnapshot.EMPTY, daysSinceInstall)
        }

        val snapshot = refreshSnapshot(state, settings, nowMs)
        val ranked = CandidateScorer(settings).rank(snapshot, boosts(state, snapshot, settings, nowMs))

        val lifecyclePlanner = LifecyclePlanner(context, settings)
        val stages = listOf(
            lifecyclePlanner.firstWeek(state, ranked, nowMs),
            lifecyclePlanner.winBack(state, ranked, nowMs),
            lifecyclePlanner.weeklyReport(state, snapshot, nowMs),
        )

        val advanced = stages.filterNotNull()
        val silentAdvances = advanced.filter { it.plan == null }
        val speaking = advanced.firstOrNull { it.plan != null }

        if (speaking != null) {
            return PlannedRun(
                decision = PlannerDecision.Post(requireNotNull(speaking.plan)),
                snapshot = snapshot,
                lifecycle = silentAdvances + speaking,
                daysSinceInstall = daysSinceInstall,
            )
        }

        if (ranked.isEmpty()) {
            return PlannedRun(
                decision = PlannerDecision.Suppress(SuppressionReason.NO_SIGNAL),
                snapshot = snapshot,
                lifecycle = silentAdvances,
                daysSinceInstall = daysSinceInstall,
            )
        }

        val available = fatigueGate.withinCooldown(ranked, state, nowMs)
        val winner = available.firstOrNull()
            ?: return PlannedRun(
                decision = PlannerDecision.Suppress(SuppressionReason.COOLDOWN),
                snapshot = snapshot,
                lifecycle = silentAdvances,
                daysSinceInstall = daysSinceInstall,
            )

        return PlannedRun(
            decision = PlannerDecision.Post(
                winner.toPlan(context, CleanerNotificationChannels.STORAGE_ALERTS),
            ),
            snapshot = snapshot,
            lifecycle = silentAdvances,
            daysSinceInstall = daysSinceInstall,
        )
    }

    private suspend fun refreshSnapshot(
        state: NotificationState,
        settings: NotificationSettings,
        nowMs: Long,
    ): SignalSnapshot {
        val cached = SignalSnapshot.fromJson(state.snapshotJson)
            .withoutStaleHeavyReadings(nowMs, settings.heavyStalenessDays)
        val merged = cached.mergedWith(cheapSignalCollector.collect(nowMs))
        stateStore.recordSnapshot(merged.toJson(), heavyScanAt = null)
        return merged
    }

    private suspend fun boosts(
        state: NotificationState,
        snapshot: SignalSnapshot,
        settings: NotificationSettings,
        nowMs: Long,
    ): Map<NotificationCandidate, Double> {
        val rewardBoosts = LifecyclePlanner(context, settings).rewardBoosts(state)
        val storageBoost = storageDropBoost(state, snapshot, settings, nowMs)
        return if (storageBoost == null) {
            rewardBoosts
        } else {
            rewardBoosts + (NotificationCandidate.STORAGE to storageBoost)
        }
    }

    private suspend fun storageDropBoost(
        state: NotificationState,
        snapshot: SignalSnapshot,
        settings: NotificationSettings,
        nowMs: Long,
    ): Double? {
        val current = snapshot[SignalType.FREE_STORAGE_PERCENT]?.bytes ?: return null
        val age = nowMs - state.freeBytesSampledAt

        if (state.freeBytesSampledAt <= 0L || age > MAX_SAMPLE_AGE_MS) {
            stateStore.recordFreeBytesSample(current, nowMs)
            return null
        }
        if (age < MIN_SAMPLE_AGE_MS || state.freeBytesEarlier <= 0L) return null

        stateStore.recordFreeBytesSample(current, nowMs)

        val dropped = state.freeBytesEarlier - current
        if (dropped <= 0L) return null

        val droppedPercent = (dropped * 100.0) / state.freeBytesEarlier
        return if (droppedPercent >= settings.storageDropPercent) settings.storageDropBoost else null
    }

    private fun suppressed(
        reason: SuppressionReason,
        snapshot: SignalSnapshot,
        daysSinceInstall: Int,
    ) = PlannedRun(
        decision = PlannerDecision.Suppress(reason),
        snapshot = snapshot,
        lifecycle = emptyList(),
        daysSinceInstall = daysSinceInstall,
    )

    private fun daysSinceInstall(state: NotificationState, nowMs: Long): Int {
        if (state.installedAt <= 0L) return 0
        return ((nowMs - state.installedAt) / TimeUnit.DAYS.toMillis(1)).toInt()
    }

    private companion object {

        val MIN_SAMPLE_AGE_MS: Long = TimeUnit.HOURS.toMillis(12)

        val MAX_SAMPLE_AGE_MS: Long = TimeUnit.HOURS.toMillis(48)
    }
}
