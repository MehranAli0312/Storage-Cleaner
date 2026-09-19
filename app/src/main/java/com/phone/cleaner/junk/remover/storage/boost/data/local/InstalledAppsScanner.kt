package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.app.admin.DevicePolicyManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.permission.UsageAccessHelper
import com.phone.cleaner.junk.remover.storage.boost.util.formatLastUsedLabel
import com.phone.cleaner.junk.remover.storage.boost.util.toReadableDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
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

    suspend fun isAppInstalled(packageName: String): Boolean = withContext(Dispatchers.IO) {
        runCatching { context.packageManager.getPackageInfo(packageName, 0) }.isSuccess
    }

    suspend fun getAllApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val deviceAdminPackages = deviceAdminPackages()
        val packageManager = context.packageManager

        appCandidates(runningOnly = false).map { candidate ->
            mapToAppInfo(
                packageInfo = candidate.packageInfo,
                appInfo = candidate.applicationInfo,
                icon = candidate.applicationInfo.loadIcon(packageManager),
                lastUsedTimeMs = candidate.lastUsedTimeMs,
                isRecentlyActive = candidate.isRecentlyActive,
                deviceAdminPackages = deviceAdminPackages,
            )
        }
    }

    fun observeRunningApps(): Flow<List<AppInfo>> = flow {
        val candidates = appCandidates(runningOnly = true)
        if (candidates.isEmpty()) {
            emit(emptyList())
            return@flow
        }

        val deviceAdminPackages = deviceAdminPackages()
        val loaded = ArrayList<AppInfo>(candidates.size)

        candidates.chunked(DETAIL_CHUNK_SIZE).forEach { chunk ->
            currentCoroutineContext().ensureActive()
            loaded += coroutineScope {
                chunk
                    .map { candidate ->
                        async {
                            mapToAppInfo(
                                packageInfo = candidate.packageInfo,
                                appInfo = candidate.applicationInfo,
                                icon = null,
                                lastUsedTimeMs = candidate.lastUsedTimeMs,
                                isRecentlyActive = true,
                                deviceAdminPackages = deviceAdminPackages,
                            )
                        }
                    }
                    .awaitAll()
            }
            emit(loaded.toList())
        }
    }.flowOn(Dispatchers.IO)

    private fun appCandidates(runningOnly: Boolean): List<AppCandidate> {
        if (!UsageAccessHelper.isGranted(context)) return emptyList()

        val lastUsedByPackage = UsageAccessHelper.getLastUsedTimeByPackage(context)
        val recentlyActivePackages = UsageAccessHelper.getRecentlyActivePackages(
            context = context,
            lookbackHours = RECENT_ACTIVITY_WINDOW_HOURS,
        )
        val hasActivityData = recentlyActivePackages.isNotEmpty()
        val currentPackage = context.packageName
        val installedPackages = installedPackages()

        return (queryLauncherPackageNames() + lastUsedByPackage.keys)
            .asSequence()
            .filter { it != currentPackage }
            .mapNotNull { packageName ->
                val packageInfo = installedPackages[packageName] ?: return@mapNotNull null
                val applicationInfo = packageInfo.applicationInfo ?: return@mapNotNull null
                val isRecentlyActive = !hasActivityData || packageName in recentlyActivePackages
                val isForceStopped = applicationInfo.flags and ApplicationInfo.FLAG_STOPPED != 0

                if (runningOnly && (isForceStopped || !isRecentlyActive)) {
                    return@mapNotNull null
                }

                AppCandidate(
                    packageInfo = packageInfo,
                    applicationInfo = applicationInfo,
                    lastUsedTimeMs = lastUsedByPackage[packageName] ?: 0L,
                    isRecentlyActive = isRecentlyActive,
                )
            }
            .sortedByDescending { it.lastUsedTimeMs }
            .toList()
    }

    private fun queryLauncherApps(includeSystemApps: Boolean): List<AppInfo> {
        val packageManager = context.packageManager
        val packageNames = queryLauncherPackageNames()
        val usageByPackage = queryUsageByPackage()
        val deviceAdminPackages = deviceAdminPackages()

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
                    icon = appInfo.loadIcon(packageManager),
                    lastUsedTimeMs = usageByPackage[packageName]?.lastUsedMs ?: 0L,
                    isRecentlyActive = true,
                    deviceAdminPackages = deviceAdminPackages,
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

    private fun installedPackages(): Map<String, PackageInfo> = runCatching {
        val packageManager = context.packageManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getInstalledPackages(PackageManager.PackageInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            packageManager.getInstalledPackages(0)
        }
    }.getOrDefault(emptyList()).associateBy { it.packageName }

    private fun deviceAdminPackages(): Set<String> {
        val dpm = context.getSystemService(DevicePolicyManager::class.java) ?: return emptySet()
        return runCatching {
            dpm.activeAdmins.orEmpty().map { it.packageName }.toSet()
        }.getOrDefault(emptySet())
    }

    private data class AppCandidate(
        val packageInfo: PackageInfo,
        val applicationInfo: ApplicationInfo,
        val lastUsedTimeMs: Long,
        val isRecentlyActive: Boolean,
    )

    private data class PackageUsage(
        val lastUsedMs: Long,
    )

    private fun queryUsageByPackage(): Map<String, PackageUsage> {
        if (!UsageAccessHelper.isGranted(context)) return emptyMap()

        val usageStatsManager =
            context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val endTime = System.currentTimeMillis()
        val startTime = endTime - TimeUnit.DAYS.toMillis(USAGE_LOOKBACK_DAYS)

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
        icon: Drawable?,
        lastUsedTimeMs: Long,
        isRecentlyActive: Boolean,
        deviceAdminPackages: Set<String>,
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
            icon = icon,
            sizeKb = (file.length() / 1024).toInt(),
            lastUsedLabel = formatLastUsedLabel(context, resolvedLastUsedMs),
            lastUsedTimeMs = resolvedLastUsedMs,
            readableDate = dateModifiedRaw.toReadableDate(),
            dateModifiedRaw = dateModifiedRaw,
            isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
            canForceStop = canForceStop(packageInfo.packageName, appInfo, deviceAdminPackages),
            versionName = packageInfo.versionName.orEmpty(),
            versionCode = versionCode,
            lastUpdateTimeMs = packageInfo.lastUpdateTime,
            isForceStopped = appInfo.flags and ApplicationInfo.FLAG_STOPPED != 0,
            isRecentlyActive = isRecentlyActive,
        )
    }

    private fun canForceStop(
        packageName: String,
        appInfo: ApplicationInfo,
        deviceAdminPackages: Set<String>,
    ): Boolean {
        if (appInfo.flags and ApplicationInfo.FLAG_PERSISTENT != 0) return false
        return packageName !in deviceAdminPackages
    }

    private companion object {
        const val RECENT_ACTIVITY_WINDOW_HOURS = 24L

        const val USAGE_LOOKBACK_DAYS = 365L

        const val DETAIL_CHUNK_SIZE = 12
    }
}
