package com.phone.cleaner.junk.remover.storage.boost.domain.models

import android.graphics.drawable.Drawable

data class UsageMeasure(
    val  screenTimeMs: Long = 0L,
    val notificationCount: Int = 0,
    val timesOpened: Int = 0,
) {
    val isEmpty: Boolean
        get() = screenTimeMs <= 0L && notificationCount <= 0 && timesOpened <= 0

    operator fun plus(other: UsageMeasure): UsageMeasure = UsageMeasure(
        screenTimeMs = screenTimeMs + other.screenTimeMs,
        notificationCount = notificationCount + other.notificationCount,
        timesOpened = timesOpened + other.timesOpened,
    )

    fun valueOf(metric: AppUsageMetric): Long = when (metric) {
        AppUsageMetric.SCREEN_TIME -> screenTimeMs
        AppUsageMetric.NOTIFICATIONS -> notificationCount.toLong()
        AppUsageMetric.TIMES_OPENED -> timesOpened.toLong()
    }
}

data class AppUsageEntry(
    val packageName: String,
    val appName: String,
    val icon: Drawable?,
    val measure: UsageMeasure = UsageMeasure(),
)

data class DayUsageTotals(
    val dayStartMs: Long,
    val measure: UsageMeasure = UsageMeasure(),
    val unlockCount: Int = 0,
) {
    fun headlineValue(metric: AppUsageMetric): Long = when (metric) {
        AppUsageMetric.TIMES_OPENED -> unlockCount.toLong()
        else -> measure.valueOf(metric)
    }
}

data class DayUsageReport(
    val totals: DayUsageTotals,
    val apps: List<AppUsageEntry> = emptyList(),
) {
    val isEmpty: Boolean get() = apps.isEmpty() && totals.measure.isEmpty

    fun appsRankedBy(metric: AppUsageMetric): List<AppUsageEntry> = apps
        .filter { it.measure.valueOf(metric) > 0L }
        .sortedWith(
            compareByDescending<AppUsageEntry> { it.measure.valueOf(metric) }
                .thenBy { it.appName.lowercase() },
        )
}

data class AppUsageSeries(
    val app: AppUsageEntry,
    val slots: List<UsageMeasure> = emptyList(),
)
