package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.phone.cleaner.junk.remover.storage.boost.accessibility.CleanerAccessibilityStatus
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppCache
import com.phone.cleaner.junk.remover.storage.boost.permission.UsageAccessHelper

class AppCacheScanner(private val context: Context) {

    fun canScan(): Boolean = UsageAccessHelper.isGranted(context)

    fun canClean(): Boolean = canScan() && CleanerAccessibilityStatus.isEnabled(context)

    fun scanAppCaches(): List<AppCache> {
        if (!canScan()) return emptyList()

        val packageManager = context.packageManager
        return launcherPackageNames()
            .filter { it != context.packageName }
            .mapNotNull { packageName ->
                val cacheBytes = AppCacheStats.cacheBytes(context, packageName)
                    ?.takeIf { it > 0L }
                    ?: return@mapNotNull null
                runCatching {
                    val appInfo = packageManager.getApplicationInfo(packageName, 0)
                    AppCache(
                        packageName = packageName,
                        appName = appInfo.loadLabel(packageManager).toString(),
                        cacheBytes = cacheBytes,
                        icon = appInfo.loadIcon(packageManager),
                    )
                }.getOrNull()
            }
            .sortedByDescending { it.cacheBytes }
    }

    fun totalCacheBytes(packageNames: Collection<String>): Long =
        packageNames.sumOf { AppCacheStats.cacheBytes(context, it) ?: 0L }

    private fun launcherPackageNames(): Set<String> {
        val launcherIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        return context.packageManager
            .queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
            .map { it.activityInfo.packageName }
            .toSet()
    }
}
