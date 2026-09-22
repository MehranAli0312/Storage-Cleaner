package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import com.phone.cleaner.junk.remover.storage.boost.accessibility.CleanerAccessibilityStatus
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BrowserApp
import com.phone.cleaner.junk.remover.storage.boost.permission.UsageAccessHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

class BrowserAppsScanner(private val context: Context) {

    fun canScan(): Boolean = UsageAccessHelper.isGranted(context)

    fun canClean(): Boolean = canScan() && CleanerAccessibilityStatus.isEnabled(context)

    suspend fun scanBrowsers(): List<BrowserApp> = withContext(Dispatchers.IO) {
        if (!canScan()) return@withContext emptyList()

        val packageManager = context.packageManager
        val defaultBrowser = defaultBrowserPackage(packageManager)

        (webHandlerPackages(packageManager) + listOfNotNull(defaultBrowser))
            .distinct()
            .filter { it != context.packageName }
            .mapNotNull { packageName ->
                currentCoroutineContext().ensureActive()

                runCatching {
                    val appInfo = packageManager.getApplicationInfo(packageName, 0)
                    BrowserApp(
                        packageName = packageName,
                        appName = appInfo.loadLabel(packageManager).toString(),
                        icon = appInfo.loadIcon(packageManager),
                    )
                }.getOrNull()
            }
            .sortedWith(
                compareByDescending<BrowserApp> { it.packageName == defaultBrowser }
                    .thenBy { it.appName.lowercase() }
            )
    }

    fun totalDataBytes(packageNames: Collection<String>): Long =
        packageNames.sumOf { AppCacheStats.appDataBytes(context, it) ?: 0L }

    private fun webHandlerPackages(packageManager: PackageManager): List<String> =
        packageManager.queryIntentActivities(schemeOnlyWebIntent(), PackageManager.MATCH_DEFAULT_ONLY)
            .map { it.activityInfo.packageName }

    private fun defaultBrowserPackage(packageManager: PackageManager): String? =
        packageManager.resolveActivity(schemeOnlyWebIntent(), PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo
            ?.packageName
            ?.takeIf { it != ANDROID_RESOLVER_PACKAGE && it != context.packageName }

    private fun schemeOnlyWebIntent(): Intent =
        Intent(Intent.ACTION_VIEW, Uri.fromParts(WEB_SCHEME, "", null))
            .addCategory(Intent.CATEGORY_BROWSABLE)

    private companion object {
        const val WEB_SCHEME = "http"
        const val ANDROID_RESOLVER_PACKAGE = "android"
    }
}
