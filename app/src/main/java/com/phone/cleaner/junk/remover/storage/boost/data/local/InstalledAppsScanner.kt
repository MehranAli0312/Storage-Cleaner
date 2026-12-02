package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.permission.UsageAccessHelper
import com.phone.cleaner.junk.remover.storage.boost.util.formatLastUsedLabel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File

class InstalledAppsScanner(
    private val context: Context,
) {

    fun isUsageAccessGranted(): Boolean = UsageAccessHelper.isGranted(context)

    suspend fun isAppInstalled(packageName: String): Boolean = withContext(Dispatchers.IO) {
        try {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        } catch (_: SecurityException) {
            true
        }
    }

    suspend fun scanUserLauncherApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val packageManager = context.packageManager
        queryLauncherPackageNames().mapNotNull { packageName ->
            currentCoroutineContext().ensureActive()
            if (packageName == context.packageName) return@mapNotNull null
            val info = try {
                @Suppress("DEPRECATION")
                packageManager.getApplicationInfo(packageName, 0)
            } catch (_: PackageManager.NameNotFoundException) {
                return@mapNotNull null
            }
            if ((info.flags and ApplicationInfo.FLAG_SYSTEM) != 0) return@mapNotNull null
            AppInfo(
                appName = info.loadLabel(packageManager).toString(),
                packageName = packageName,
                isLauncherApp = true,
            )
        }.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.appName.ifBlank { it.packageName } })
    }

    suspend fun scanInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        if (!isUsageAccessGranted()) return@withContext emptyList()

        val lastUsedByPackage = UsageAccessHelper.getLastUsedTimeByPackage(context)
        val recentlyActivePackages = UsageAccessHelper.getRecentlyActivePackages(
            context = context,
            lookbackHours = RECENT_ACTIVITY_WINDOW_HOURS,
        )
        val hasActivityData = recentlyActivePackages.isNotEmpty()
        val launcherPackages = queryLauncherPackageNames()
        val installedPackages = installedPackages()
        val deviceAdminPackages = deviceAdminPackages()
        val currentPackage = context.packageName

        val apps = ArrayList<AppInfo>(installedPackages.size)

        (launcherPackages + lastUsedByPackage.keys).forEach { packageName ->
            currentCoroutineContext().ensureActive()

            if (packageName == currentPackage) return@forEach

            val packageInfo = installedPackages[packageName] ?: return@forEach
            val applicationInfo = packageInfo.applicationInfo ?: return@forEach

            apps += mapToAppInfo(
                packageInfo = packageInfo,
                appInfo = applicationInfo,
                lastUsedTimeMs = lastUsedByPackage[packageName] ?: 0L,
                isRecentlyActive = !hasActivityData || packageName in recentlyActivePackages,
                isLauncherApp = packageName in launcherPackages,
                deviceAdminPackages = deviceAdminPackages,
            )
        }

        apps.sortedByDescending { it.lastUsedTimeMs }
    }

    private fun queryLauncherPackageNames(): Set<String> {
        val launcherIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        return runCatching {
            context.packageManager
                .queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
                .map { it.activityInfo.packageName }
                .toSet()
        }.getOrDefault(emptySet())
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

    private fun mapToAppInfo(
        packageInfo: PackageInfo,
        appInfo: ApplicationInfo,
        lastUsedTimeMs: Long,
        isRecentlyActive: Boolean,
        isLauncherApp: Boolean,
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
            sizeKb = (file.length() / 1024).toInt(),
            lastUsedLabel = formatLastUsedLabel(context, resolvedLastUsedMs),
            lastUsedTimeMs = resolvedLastUsedMs,
            dateModifiedRaw = dateModifiedRaw,
            isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
            canForceStop = canForceStop(packageInfo.packageName, appInfo, deviceAdminPackages),
            versionName = packageInfo.versionName.orEmpty(),
            versionCode = versionCode,
            lastUpdateTimeMs = packageInfo.lastUpdateTime,
            firstInstallTimeMs = packageInfo.firstInstallTime,
            isForceStopped = appInfo.flags and ApplicationInfo.FLAG_STOPPED != 0,
            isRecentlyActive = isRecentlyActive,
            isLauncherApp = isLauncherApp,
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
    }
}
