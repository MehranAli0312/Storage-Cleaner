package com.example.alldoccompose.data.local

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import com.example.alldoccompose.domain.models.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class InstalledAppsScanner(
    private val context: Context
) {

    suspend fun getUserInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        context.packageManager
            .getInstalledPackages(0)
            .mapNotNull { packageInfo ->
                val appInfo = packageInfo.applicationInfo ?: return@mapNotNull null

                if ((appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0) {
                    return@mapNotNull null
                }

                mapToAppInfo(
                    packageInfo = packageInfo,
                    appInfo = appInfo
                )
            }
    }

    suspend fun getSystemApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        context.packageManager
            .getInstalledPackages(0)
            .mapNotNull { packageInfo ->
                val appInfo = packageInfo.applicationInfo ?: return@mapNotNull null

                if ((appInfo.flags and ApplicationInfo.FLAG_SYSTEM) == 0) {
                    return@mapNotNull null
                }

                mapToAppInfo(
                    packageInfo = packageInfo,
                    appInfo = appInfo
                )
            }
    }

    private fun mapToAppInfo(
        packageInfo: PackageInfo,
        appInfo: ApplicationInfo
    ): AppInfo {
        val file = File(appInfo.sourceDir)

        return AppInfo(
            appName = appInfo
                .loadLabel(context.packageManager)
                .toString(),
            path = appInfo.sourceDir,
            packageName = packageInfo.packageName,
            icon = appInfo.loadIcon(context.packageManager),
            sizeKb = (file.length() / 1024).toInt()
        )
    }
}
