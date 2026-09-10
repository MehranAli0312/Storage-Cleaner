package com.phone.cleaner.junk.remover.storage.boost.notification.daily

data class NotificationPlan(
    val candidateId: String,
    val route: String,
    val channelId: String,
    val content: NotificationContent,
    val reportedValue: String,
    val isReward: Boolean,
)

enum class SuppressionReason(val value: String) {
    CAP("cap"),

    APP_OPENED("app_opened"),

    COOLDOWN("cooldown"),

    IGNORE_BACKOFF("ignore_backoff"),

    GRACE("grace"),

    QUIET_HOURS("quiet_hours"),

    NO_SIGNAL("no_signal"),

    KILL_SWITCH("kill_switch"),
}

sealed interface PlannerDecision {

    data class Post(val plan: NotificationPlan) : PlannerDecision

    data class Suppress(val reason: SuppressionReason) : PlannerDecision
}
