package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * What a lifecycle stage decided.
 *
 * [plan] is null when the stage has nothing to say but has still moved on — the day-three
 * introduction on a device where the user has already found all three features, for
 * instance. The caller records the advance and falls through to the regular pool, so a
 * stage can never wedge the sequence by having nothing to send.
 */
data class LifecycleSelection(
    val plan: NotificationPlan?,
    val firstWeekStep: Int? = null,
    val weeklyReportAt: Long? = null,
    val winbackStage: Int? = null,
    val winbackExhausted: Boolean = false,
)

/**
 * The ladders that run ahead of the regular pool.
 *
 * Three users are not the same user. Someone in their first week is deciding whether to
 * keep the app; someone who comes back every day wants the reward, not another problem;
 * someone who has not opened it in two months is nearly gone. Each gets its own sequence,
 * and each of those outranks whatever tonight's highest-scoring candidate happens to be.
 *
 * The win-back ladder is the one worth reading twice: it stops itself. Three attempts and
 * then never again, because a user who has ignored sixty days of silence and one last
 * message is not going to be retrieved by a fourth — they are going to leave a one-star
 * review about notifications.
 */
class LifecyclePlanner(
    private val context: Context,
    private val settings: NotificationSettings,
) {

    /**
     * The first week, in three steps: the biggest thing the first scan found, a feature the
     * user has not opened yet, and what the week actually added up to.
     */
    fun firstWeek(
        state: NotificationState,
        ranked: List<ScoredCandidate>,
        nowMs: Long,
    ): LifecycleSelection? {
        val days = daysSinceInstall(state, nowMs)
        if (days < 0 || state.firstWeekStep > STEP_WEEK_SUMMARY) return null

        return when (state.firstWeekStep) {
            STEP_FIRST_FIND -> if (days >= DAY_FIRST_FIND) firstFind(ranked) else null
            STEP_UNOPENED_FEATURE -> if (days >= DAY_UNOPENED_FEATURE) {
                unopenedFeature(state, ranked)
            } else {
                null
            }

            STEP_WEEK_SUMMARY -> if (days >= DAY_WEEK_SUMMARY) weekSummary(state) else null
            else -> null
        }
    }

    /**
     * The Sunday report, on the delta since the last one.
     *
     * A week that freed nothing gets no report: the number is the message, and "you freed
     * 0 B this week" is worse than silence.
     */
    fun weeklyReport(
        state: NotificationState,
        snapshot: SignalSnapshot,
        nowMs: Long,
    ): LifecycleSelection? {
        if (!isSunday(nowMs)) return null
        if (nowMs - state.lastWeeklyReportAt < TimeUnit.DAYS.toMillis(MIN_REPORT_GAP_DAYS)) {
            return null
        }

        val freed = state.lifetimeFreedBytes - state.weekStartFreedBytes
        if (freed <= 0L) return null

        val notifications = snapshot[SignalType.BLOCKED_NOTIFICATIONS_WEEK]?.count
        return LifecycleSelection(
            plan = NotificationPlan(
                candidateId = CANDIDATE_WEEKLY_REPORT,
                route = NavRoute.AiCleanerScreenRoute.route,
                channelId = CleanerNotificationChannels.WEEKLY_REPORT,
                content = NotificationCopy.weeklyReport(context, freed, notifications),
                reportedValue = freed.toString(),
                isReward = true,
            ),
            weeklyReportAt = nowMs,
        )
    }

    /**
     * One message at each of three lengths of silence, then nothing, ever.
     *
     * Each attempt carries the best real number the device has, because a win-back with no
     * figure in it is exactly the message that got ignored the first time.
     */
    fun winBack(
        state: NotificationState,
        ranked: List<ScoredCandidate>,
        nowMs: Long,
    ): LifecycleSelection? {
        if (state.winbackExhausted) return null
        if (state.lastAppOpenAt <= 0L) return null

        val stages = settings.winbackDays
        val stage = state.winbackStage
        if (stage >= stages.size) return null

        val silentDays = (nowMs - state.lastAppOpenAt) / TimeUnit.DAYS.toMillis(1)
        if (silentDays < stages[stage]) return null

        val best = ranked.firstOrNull() ?: return null
        return LifecycleSelection(
            plan = best.toPlan(context, CleanerNotificationChannels.STORAGE_ALERTS),
            winbackStage = stage + 1,
            winbackExhausted = stage + 1 >= stages.size,
        )
    }

    /**
     * Nudges the reward candidates up when the recent mix has been all problems.
     *
     * Left alone the pool is almost entirely things that are wrong with the phone, and an
     * app that only ever brings bad news gets muted. The boost is a weight multiplier
     * rather than a forced send, so a reward candidate still has to have a real number
     * behind it to win.
     */
    fun rewardBoosts(state: NotificationState): Map<NotificationCandidate, Double> {
        if (state.recentSends.isEmpty()) return emptyMap()

        val rewardShare = state.recentSends.count { it.isReward }.toDouble() /
            state.recentSends.size
        if (rewardShare >= settings.rewardRatioTarget) return emptyMap()

        return NotificationCandidate.entries
            .filter { it.isReward }
            .associateWith { REWARD_BOOST }
    }

    /** The biggest thing the first heavy scan turned up — nothing manufactured for day one. */
    private fun firstFind(ranked: List<ScoredCandidate>): LifecycleSelection? {
        val best = ranked.firstOrNull() ?: return null
        return LifecycleSelection(
            plan = best.toPlan(context, CleanerNotificationChannels.STORAGE_ALERTS),
            firstWeekStep = STEP_UNOPENED_FEATURE,
        )
    }

    /**
     * A feature the user has not been to yet, introduced by its own number.
     *
     * When there is nothing left to introduce the step still advances, with nothing sent,
     * so the sequence reaches its summary instead of stalling on day three forever.
     */
    private fun unopenedFeature(
        state: NotificationState,
        ranked: List<ScoredCandidate>,
    ): LifecycleSelection {
        val introduction = ranked.firstOrNull { scored ->
            scored.candidate in INTRODUCTION_CANDIDATES &&
                scored.candidate.route !in state.seenRoutes
        }
        return LifecycleSelection(
            plan = introduction?.toPlan(context, CleanerNotificationChannels.TIPS),
            firstWeekStep = STEP_WEEK_SUMMARY,
        )
    }

    private fun weekSummary(state: NotificationState): LifecycleSelection {
        val freed = state.lifetimeFreedBytes
        val plan = if (freed > 0L) {
            NotificationPlan(
                candidateId = CANDIDATE_FIRST_WEEK,
                route = NavRoute.AiCleanerScreenRoute.route,
                channelId = CleanerNotificationChannels.WEEKLY_REPORT,
                content = NotificationCopy.firstWeekSummary(context, freed),
                reportedValue = freed.toString(),
                isReward = true,
            )
        } else {
            null
        }
        return LifecycleSelection(plan = plan, firstWeekStep = STEP_DONE)
    }

    private fun daysSinceInstall(state: NotificationState, nowMs: Long): Int {
        if (state.installedAt <= 0L) return -1
        return ((nowMs - state.installedAt) / TimeUnit.DAYS.toMillis(1)).toInt()
    }

    private fun isSunday(nowMs: Long): Boolean = Calendar.getInstance()
        .apply { timeInMillis = nowMs }
        .get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY

    private companion object {

        const val STEP_FIRST_FIND = 0
        const val STEP_UNOPENED_FEATURE = 1
        const val STEP_WEEK_SUMMARY = 2
        const val STEP_DONE = 3

        const val DAY_FIRST_FIND = 1
        const val DAY_UNOPENED_FEATURE = 3
        const val DAY_WEEK_SUMMARY = 7

        /** Reported as candidates so the two sequence messages show up in the same funnel. */
        const val CANDIDATE_FIRST_WEEK = "c_first_week"
        const val CANDIDATE_WEEKLY_REPORT = "c_weekly_report"

        /** A Sunday-to-Sunday gap, minus a day so a slightly early run still counts. */
        const val MIN_REPORT_GAP_DAYS = 6L

        const val REWARD_BOOST = 1.5

        /** The three features a first-week user is least likely to have found unaided. */
        val INTRODUCTION_CANDIDATES = setOf(
            NotificationCandidate.WHATSAPP,
            NotificationCandidate.DUPLICATE,
            NotificationCandidate.COMPRESS,
        )
    }
}

/** Turns a ranked candidate into the message that goes out, on the channel it belongs to. */
internal fun ScoredCandidate.toPlan(context: Context, channelId: String): NotificationPlan =
    NotificationPlan(
        candidateId = candidate.id,
        route = candidate.route,
        channelId = channelId,
        content = NotificationCopy.forCandidate(context, this),
        reportedValue = when (candidate.signal.unit) {
            SignalUnit.BYTES -> reading.bytes.toString()
            SignalUnit.COUNT, SignalUnit.PERCENT -> reading.count.toString()
        },
        isReward = candidate.isReward,
    )
