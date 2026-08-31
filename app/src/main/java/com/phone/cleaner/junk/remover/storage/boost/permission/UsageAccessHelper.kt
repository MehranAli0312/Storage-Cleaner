package com.phone.cleaner.junk.remover.storage.boost.permission

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import android.os.Process
import java.util.concurrent.TimeUnit

object UsageAccessHelper {

    fun isGranted(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    /** packageName -> lastTimeUsed (ms). Empty when Usage Access is not granted. */
    fun getLastUsedTimeByPackage(context: Context, lookbackDays: Long = 365L): Map<String, Long> {
        return getUsageStatsByPackage(context, lookbackDays)
    }

    /** Every package usage stats knows about, including ones with no launcher entry. */
    fun getVisiblePackageNames(context: Context, lookbackDays: Long = 365L): Set<String> =
        getUsageStatsByPackage(context, lookbackDays).keys

    /**
     * Packages that produced any usage event within [lookbackHours].
     * Empty when Usage Access is not granted, which callers must treat as "unknown"
     * rather than "nothing is active".
     */
    fun getRecentlyActivePackages(context: Context, lookbackHours: Long = 24L): Set<String> {
        if (!isGranted(context)) return emptySet()

        val usageStatsManager =
            context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
                ?: return emptySet()

        val end = System.currentTimeMillis()
        val begin = (end - TimeUnit.HOURS.toMillis(lookbackHours)).coerceAtLeast(0L)

        return runCatching {
            val packages = mutableSetOf<String>()
            val events = usageStatsManager.queryEvents(begin, end)
            val event = UsageEvents.Event()
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                event.packageName?.takeIf { it.isNotBlank() }?.let(packages::add)
            }
            packages
        }.getOrDefault(emptySet())
    }

    private fun getUsageStatsByPackage(
        context: Context,
        lookbackDays: Long,
    ): Map<String, Long> {
        if (!isGranted(context)) return emptyMap()

        val usageStatsManager =
            context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
                ?: return emptyMap()

        val end = System.currentTimeMillis()
        val begin = (end - TimeUnit.DAYS.toMillis(lookbackDays)).coerceAtLeast(0L)

        val aggregated = runCatching {
            usageStatsManager.queryAndAggregateUsageStats(begin, end)
                .mapValues { (_, stats) -> stats.lastTimeUsed }
        }.getOrDefault(emptyMap())

        if (aggregated.isNotEmpty()) return aggregated

        val intervals = intArrayOf(
            UsageStatsManager.INTERVAL_BEST,
            UsageStatsManager.INTERVAL_DAILY,
            UsageStatsManager.INTERVAL_WEEKLY,
            UsageStatsManager.INTERVAL_MONTHLY,
            UsageStatsManager.INTERVAL_YEARLY,
        )

        for (interval in intervals) {
            val mapped = runCatching {
                usageStatsManager
                    .queryUsageStats(interval, begin, end)
                    .orEmpty()
                    .groupBy { it.packageName }
                    .mapValues { (_, list) -> list.maxOf { stat -> stat.lastTimeUsed } }
            }.getOrDefault(emptyMap())

            if (mapped.isNotEmpty()) return mapped
        }

        return emptyMap()
    }
}
