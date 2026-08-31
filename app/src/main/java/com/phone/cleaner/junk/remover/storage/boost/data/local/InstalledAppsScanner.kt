package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.permission.UsageAccessHelper
import com.phone.cleaner.junk.remover.storage.boost.util.formatLastUsedLabel
import com.phone.cleaner.junk.remover.storage.boost.util.toReadableDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit

class InstalledAppsScanner(
    private val context: Context,
) {

    suspend fun getUserInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        if (!UsageAccessHelper.isGranted(context)) {
            return@withContext emptyList()
        }

        queryLauncherApps(includeSystemApps = false)
    }

    suspend fun getSystemApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        if (!UsageAccessHelper.isGranted(context)) {
            return@withContext emptyList()
        }

        queryLauncherApps(includeSystemApps = true)
    }

    private fun queryLauncherApps(includeSystemApps: Boolean): List<AppInfo> {
        val packageManager = context.packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val packageNames = packageManager
            .queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
            .map { it.activityInfo.packageName }
            .distinct()

        val usageByPackage = queryUsageByPackage()

        val currentPackage = context.packageName

        return packageNames.mapNotNull { packageName ->
            if (packageName == currentPackage) return@mapNotNull null

            runCatching {
                val appInfo = packageManager.getApplicationInfo(packageName, 0)
                val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                when {
                    includeSystemApps && !isSystemApp -> return@mapNotNull null
                    !includeSystemApps && isSystemApp -> return@mapNotNull null
                }

                val packageInfo = packageManager.getPackageInfo(packageName, 0)
                mapToAppInfo(
                    packageInfo = packageInfo,
                    appInfo = appInfo,
                    usage = usageByPackage[packageName],
                )
            }.getOrNull()
        }
    }

    private data class PackageUsage(
        val lastUsedMs: Long,
    )

    private fun queryUsageByPackage(): Map<String, PackageUsage> {
        if (!UsageAccessHelper.isGranted(context)) return emptyMap()

        val usageStatsManager =
            context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val endTime = System.currentTimeMillis()
        val startTime = endTime - TimeUnit.DAYS.toMillis(365)

        return usageStatsManager
            .queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startTime, endTime)
            .groupBy { it.packageName }
            .mapValues { (_, stats) ->
                PackageUsage(
                    lastUsedMs = stats.maxOf { stat -> stat.lastTimeUsed },
                )
            }
    }

    private fun mapToAppInfo(
        packageInfo: PackageInfo,
        appInfo: ApplicationInfo,
        usage: PackageUsage?,
    ): AppInfo {
        val file = File(appInfo.sourceDir)
        val lastUsedTimeMs = usage?.lastUsedMs?.takeIf { it > 0L } ?: 0L
        val dateModifiedRaw = if (lastUsedTimeMs > 0L) {
            lastUsedTimeMs / 1000L
        } else {
            (packageInfo.lastUpdateTime.takeIf { it > 0L } ?: file.lastModified()) / 1000L
        }

        return AppInfo(
            appName = appInfo.loadLabel(context.packageManager).toString(),
            path = appInfo.sourceDir,
            packageName = packageInfo.packageName,
            icon = appInfo.loadIcon(context.packageManager),
            sizeKb = (file.length() / 1024).toInt(),
            lastUsedLabel = formatLastUsedLabel(context, lastUsedTimeMs),
            lastUsedTimeMs = lastUsedTimeMs,
            readableDate = dateModifiedRaw.toReadableDate(),
            dateModifiedRaw = dateModifiedRaw,
        )
    }
}
