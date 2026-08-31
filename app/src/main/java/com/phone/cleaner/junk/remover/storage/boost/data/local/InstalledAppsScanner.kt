package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.app.admin.DevicePolicyManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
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

    /**
     * Every package the device can report on — launcher entries plus the background-only
     * packages usage stats knows about. Process Manager needs the wider set because a
     * service with no launcher icon can still be holding memory.
     */
    suspend fun getAllApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val packageManager = context.packageManager
        val lastUsedByPackage = UsageAccessHelper.getLastUsedTimeByPackage(context)
        val recentlyActivePackages = UsageAccessHelper.getRecentlyActivePackages(
            context = context,
            lookbackHours = RECENT_ACTIVITY_WINDOW_HOURS,
        )
        // Without Usage Access there is no way to tell activity apart, so every app is
        // reported as active instead of silently emptying the list.
        val hasActivityData = recentlyActivePackages.isNotEmpty()
        val currentPackage = context.packageName
        val packageNames = queryLauncherPackageNames() +
            UsageAccessHelper.getVisiblePackageNames(context)

        packageNames
            .filter { it != currentPackage }
            .mapNotNull { packageName ->
                runCatching {
                    mapToAppInfo(
                        packageInfo = packageManager.getPackageInfo(packageName, 0),
                        appInfo = packageManager.getApplicationInfo(packageName, 0),
                        lastUsedTimeMs = lastUsedByPackage[packageName] ?: 0L,
                        isRecentlyActive = !hasActivityData ||
                            packageName in recentlyActivePackages,
                    )
                }.getOrNull()
            }
            .sortedByDescending { it.lastUsedTimeMs }
    }

    private fun queryLauncherApps(includeSystemApps: Boolean): List<AppInfo> {
        val packageManager = context.packageManager
        val packageNames = queryLauncherPackageNames()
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
                    lastUsedTimeMs = usageByPackage[packageName]?.lastUsedMs ?: 0L,
                    isRecentlyActive = true,
                )
            }.getOrNull()
        }
    }

    private fun queryLauncherPackageNames(): Set<String> {
        val launcherIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        return context.packageManager
            .queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
            .map { it.activityInfo.packageName }
            .toSet()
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
        lastUsedTimeMs: Long,
        isRecentlyActive: Boolean,
    ): AppInfo {
        val file = File(appInfo.sourceDir)
        val resolvedLastUsedMs = lastUsedTimeMs.takeIf { it > 0L } ?: 0L
        val dateModifiedRaw = if (resolvedLastUsedMs > 0L) {
            resolvedLastUsedMs / 1000L
        } else {
            (packageInfo.lastUpdateTime.takeIf { it > 0L } ?: file.lastModified()) / 1000L
        }

        val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            packageInfo.versionCode.toLong()
        }

        return AppInfo(
            appName = appInfo.loadLabel(context.packageManager).toString(),
            path = appInfo.sourceDir,
            packageName = packageInfo.packageName,
            icon = appInfo.loadIcon(context.packageManager),
            sizeKb = (file.length() / 1024).toInt(),
            lastUsedLabel = formatLastUsedLabel(context, resolvedLastUsedMs),
            lastUsedTimeMs = resolvedLastUsedMs,
            readableDate = dateModifiedRaw.toReadableDate(),
            dateModifiedRaw = dateModifiedRaw,
            isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
            canForceStop = canForceStop(packageInfo.packageName, appInfo),
            versionName = packageInfo.versionName.orEmpty(),
            versionCode = versionCode,
            lastUpdateTimeMs = packageInfo.lastUpdateTime,
            isForceStopped = appInfo.flags and ApplicationInfo.FLAG_STOPPED != 0,
            isRecentlyActive = isRecentlyActive,
        )
    }

    /** Persistent system packages and active device admins cannot be force stopped. */
    private fun canForceStop(packageName: String, appInfo: ApplicationInfo): Boolean {
        if (appInfo.flags and ApplicationInfo.FLAG_PERSISTENT != 0) return false
        val dpm = context.getSystemService(DevicePolicyManager::class.java) ?: return true
        return dpm.activeAdmins.orEmpty().none { it.packageName == packageName }
    }

    private companion object {
        const val RECENT_ACTIVITY_WINDOW_HOURS = 24L
    }
}
