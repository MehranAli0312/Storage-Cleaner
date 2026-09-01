package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.Context
import java.util.concurrent.TimeUnit

/**
 * One run's outcome, with everything the caller has to write down afterwards.
 *
 * [lifecycle] is a list, not the single stage that won, because more than one can move in
 * a run: a stage that had nothing to send has still advanced and must be recorded, or the
 * sequence repeats the same step tomorrow. What it deliberately excludes is a stage that
 * produced a message another stage outranked — recording that one would consume a week's
 * report, or a rung of the win-back ladder, on a notification that never went out.
 */
data class PlannedRun(
    val decision: PlannerDecision,
    val snapshot: SignalSnapshot,
    val lifecycle: List<LifecycleSelection>,
    val daysSinceInstall: Int,
)

/**
 * The decision, start to finish: what the device looks like tonight, whether the app has
 * earned the right to say anything about it, and if so which single thing it says.
 *
 * The order of the gates is the order of their authority. The kill switch answers to no
 * rule; the quiet window answers to nothing below it, lifecycle sequences included; then
 * come the fatigue rules; and only what survives all of that gets scored. Everything that
 * blocks is named, because a device that has gone quiet has to be explainable from the logs
 * rather than by guessing.
 */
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
        // Stages that moved on without a message are recorded whatever else happens; the
        // first stage that does have one ends the search and is recorded alongside them.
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

    /**
     * Fresh cheap readings over whatever the last heavy scan left behind, with anything
     * too old dropped.
     *
     * The merged result is written back so the next run starts from it, and so the heavy
     * half survives a run that could not reach the storage volume.
     */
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

    /**
     * Weight multipliers for tonight: the reward correction, and the storage-drop boost.
     *
     * A device that lost a fifth of its free space in a day has a different problem from
     * one that has been sitting at the same level for a month, and the score alone cannot
     * tell them apart — it only sees the level.
     */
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

    /**
     * Compares free space against the reading taken a day or so ago, and refreshes that
     * reference point once it is old enough to be worth replacing.
     *
     * A sample younger than the window is not yet a comparison, and one much older is not a
     * daily drop any more — both are ignored rather than stretched to fit.
     */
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

        /** Below this the two readings are the same day, not a day apart. */
        val MIN_SAMPLE_AGE_MS: Long = TimeUnit.HOURS.toMillis(12)

        /** Past this the older reading no longer describes a 24-hour drop. */
        val MAX_SAMPLE_AGE_MS: Long = TimeUnit.HOURS.toMillis(48)
    }
}
