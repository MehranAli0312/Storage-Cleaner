package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.app.usage.UsageStatsManager

/**
 * Per-package foreground time for a window, straight from the platform's aggregation.
 *
 * `queryAndAggregateUsageStats` already sums per package and is what the system's own
 * screen-time figures are built on. The interval-based `queryUsageStats` is the older API
 * kept as a fallback for devices where the aggregate call returns nothing.
 */
object ForegroundTimeQuery {

    fun totalsByPackage(
        usageStatsManager: UsageStatsManager,
        startMs: Long,
        endMs: Long,
    ): Map<String, Long> {
        if (endMs <= startMs) return emptyMap()

        val aggregated = runCatching {
            usageStatsManager.queryAndAggregateUsageStats(startMs, endMs)
                .mapValues { (_, stats) -> stats.totalTimeInForeground }
                .filterValues { it > 0L }
        }.getOrDefault(emptyMap())

        if (aggregated.isNotEmpty()) return aggregated

        val intervals = intArrayOf(
            UsageStatsManager.INTERVAL_DAILY,
            UsageStatsManager.INTERVAL_BEST,
        )

        intervals.forEach { interval ->
            val summed = runCatching {
                usageStatsManager.queryUsageStats(interval, startMs, endMs)
                    .orEmpty()
                    .groupBy { it.packageName }
                    .mapValues { (_, stats) -> stats.sumOf { it.totalTimeInForeground } }
                    .filterValues { it > 0L }
            }.getOrDefault(emptyMap())

            if (summed.isNotEmpty()) return summed
        }

        return emptyMap()
    }
}
