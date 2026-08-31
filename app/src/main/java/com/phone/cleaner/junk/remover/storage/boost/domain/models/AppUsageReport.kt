package com.phone.cleaner.junk.remover.storage.boost.domain.models

import android.graphics.drawable.Drawable

/**
 * The three figures every App Usage view is built from, measured over one window.
 *
 * They travel together because one pass over the platform's usage events produces all
 * three at once, and each screen simply picks the one [AppUsageMetric] asks for.
 */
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

    /** The figure an app is ranked and charted by under [metric]. */
    fun valueOf(metric: AppUsageMetric): Long = when (metric) {
        AppUsageMetric.SCREEN_TIME -> screenTimeMs
        AppUsageMetric.NOTIFICATIONS -> notificationCount.toLong()
        AppUsageMetric.TIMES_OPENED -> timesOpened.toLong()
    }
}

/** One app's measured usage over the window its report covers. */
data class AppUsageEntry(
    val packageName: String,
    val appName: String,
    val icon: Drawable?,
    val measure: UsageMeasure = UsageMeasure(),
)

/**
 * What the device as a whole did in one day.
 *
 * [unlockCount] sits outside [measure] because it belongs to the device rather than to any
 * app — nothing can "unlock" an app, so it has no per-app counterpart to be summed from.
 */
data class DayUsageTotals(
    val dayStartMs: Long,
    val measure: UsageMeasure = UsageMeasure(),
    val unlockCount: Int = 0,
) {
    /**
     * The device-level headline shown above the per-app breakdown.
     *
     * Times opened is the one metric with no meaningful device-wide sum: adding up how
     * often every app was opened says less than how often the phone itself was picked up,
     * which is the unlock count the design puts there.
     */
    fun headlineValue(metric: AppUsageMetric): Long = when (metric) {
        AppUsageMetric.TIMES_OPENED -> unlockCount.toLong()
        else -> measure.valueOf(metric)
    }
}

/** A finished day: what the device did, and which apps it did it with. */
data class DayUsageReport(
    val totals: DayUsageTotals,
    val apps: List<AppUsageEntry> = emptyList(),
) {
    val isEmpty: Boolean get() = apps.isEmpty() && totals.measure.isEmpty

    /** Apps ranked by [metric], heaviest first, with anything unmeasured dropped. */
    fun appsRankedBy(metric: AppUsageMetric): List<AppUsageEntry> = apps
        .filter { it.measure.valueOf(metric) > 0L }
        .sortedWith(
            compareByDescending<AppUsageEntry> { it.measure.valueOf(metric) }
                .thenBy { it.appName.lowercase() },
        )
}

/**
 * One app measured across a run of equal slots — the seven days of a week, or the
 * twenty-four hours of a day.
 */
data class AppUsageSeries(
    val app: AppUsageEntry,
    val slots: List<UsageMeasure> = emptyList(),
)
