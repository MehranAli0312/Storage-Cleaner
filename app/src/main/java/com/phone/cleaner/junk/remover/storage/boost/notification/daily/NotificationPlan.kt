package com.phone.cleaner.junk.remover.storage.boost.notification.daily

/**
 * A notification that is cleared to go out, with everything the poster and the analytics
 * both need.
 *
 * [reportedValue] is the number as the user will read it. It is carried rather than
 * recomputed so that the figure in the title, the figure in `notif_shown` and the figure in
 * `notif_tapped` are provably the same one.
 */
data class NotificationPlan(
    val candidateId: String,
    val route: String,
    val channelId: String,
    val content: NotificationContent,
    val reportedValue: String,
    val isReward: Boolean,
)

/**
 * Why nothing went out.
 *
 * Every one of these is logged. Without them a production device that has gone quiet is
 * indistinguishable from one that is broken, and the difference between "the rules are
 * working" and "the worker stopped running" is exactly what has to be answerable.
 */
enum class SuppressionReason(val value: String) {
    /** Today's one notification has already been used. */
    CAP("cap"),

    /** The user opened the app themselves today; they do not need calling. */
    APP_OPENED("app_opened"),

    /** Every candidate that qualifies has been sent too recently. */
    COOLDOWN("cooldown"),

    /** The ignore ladder has slowed the cadence, or paused it outright. */
    IGNORE_BACKOFF("ignore_backoff"),

    /** Inside the first 48 hours, before the first meaningful scan. */
    GRACE("grace"),

    /** The slot drifted into the quiet window between 22:00 and 08:00. */
    QUIET_HOURS("quiet_hours"),

    /** Nothing crossed its threshold. Silence beats a message with no number in it. */
    NO_SIGNAL("no_signal"),

    /** Remote Config has switched the whole system off. */
    KILL_SWITCH("kill_switch"),
}

/** What a planner run decided to do. */
sealed interface PlannerDecision {

    data class Post(val plan: NotificationPlan) : PlannerDecision

    data class Suppress(val reason: SuppressionReason) : PlannerDecision
}
