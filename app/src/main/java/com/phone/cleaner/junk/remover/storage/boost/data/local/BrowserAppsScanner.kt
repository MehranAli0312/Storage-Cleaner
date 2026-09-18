package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import com.phone.cleaner.junk.remover.storage.boost.accessibility.CleanerAccessibilityStatus
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BrowserApp
import com.phone.cleaner.junk.remover.storage.boost.permission.UsageAccessHelper

class BrowserAppsScanner(private val context: Context) {

    fun hasAccess(): Boolean =
        UsageAccessHelper.isGranted(context) && CleanerAccessibilityStatus.isEnabled(context)

    fun scanBrowsers(): List<BrowserApp> {
        if (!hasAccess()) return emptyList()

        val packageManager = context.packageManager
        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(BROWSER_PROBE_URL))
            .addCategory(Intent.CATEGORY_BROWSABLE)

        return packageManager.queryIntentActivities(browserIntent, PackageManager.MATCH_ALL)
            .map { it.activityInfo.packageName }
            .distinct()
            .filter { it != context.packageName }
            .mapNotNull { packageName ->
                runCatching {
                    val appInfo = packageManager.getApplicationInfo(packageName, 0)
                    BrowserApp(
                        packageName = packageName,
                        appName = appInfo.loadLabel(packageManager).toString(),
                        icon = appInfo.loadIcon(packageManager),
                    )
                }.getOrNull()
            }
            .sortedBy { it.appName.lowercase() }
    }

    fun totalDataBytes(packageNames: Collection<String>): Long =
        packageNames.sumOf { AppCacheStats.appDataBytes(context, it) ?: 0L }

    private companion object {
        const val BROWSER_PROBE_URL = "https://www.example.com"
    }
}
