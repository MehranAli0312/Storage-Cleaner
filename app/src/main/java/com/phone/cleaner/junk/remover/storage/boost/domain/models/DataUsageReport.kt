package com.phone.cleaner.junk.remover.storage.boost.domain.models

/** One app's share of a period's traffic, received and sent combined. */
data class AppDataUsage(
    val app: AppInfo,
    val bytes: Long,
)

/**
 * A finished data-usage reading.
 *
 * [totalBytes] is the device total the platform reports for the period, which is larger
 * than the sum of [apps]: traffic the system itself accounts for has no installed app to
 * attribute it to. Showing the device figure as the headline keeps it honest rather than
 * quietly under-reporting.
 */
data class DataUsageReport(
    val totalBytes: Long,
    val dailyBytes: List<Long>,
    val apps: List<AppDataUsage>,
) {
    val isEmpty: Boolean get() = totalBytes <= 0L && apps.isEmpty()

    /** Largest single app total, the denominator each row's bar is drawn against. */
    val peakAppBytes: Long get() = apps.maxOfOrNull { it.bytes } ?: 0L
}
