package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

class InstalledAppsScanner(
    private val context: Context,
) {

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
            )
        }.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.appName.ifBlank { it.packageName } })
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
}
