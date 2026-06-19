package com.example.alldoccompose.data.local

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import com.example.alldoccompose.domain.models.PhoneApps
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class PhoneAppsScanner(
    private val context: Context
) {

    suspend fun getPhoneSystemApps(): List<PhoneApps> = withContext(Dispatchers.IO) {
        context.packageManager
            .getInstalledPackages(0)
            .mapNotNull { packageInfo ->
                val appInfo = packageInfo.applicationInfo ?: return@mapNotNull null

                if ((appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0) {
                    return@mapNotNull null
                }

                mapToPhoneApps(
                    packageInfo = packageInfo,
                    appInfo = appInfo
                )
            }
    }

    suspend fun getInstalledApps(): List<PhoneApps> = withContext(Dispatchers.IO) {
        context.packageManager
            .getInstalledPackages(0)
            .mapNotNull { packageInfo ->
                val appInfo = packageInfo.applicationInfo ?: return@mapNotNull null

                if ((appInfo.flags and ApplicationInfo.FLAG_SYSTEM) == 0) {
                    return@mapNotNull null
                }

                mapToPhoneApps(
                    packageInfo = packageInfo,
                    appInfo = appInfo
                )
            }
    }

    private fun mapToPhoneApps(
        packageInfo: PackageInfo,
        appInfo: ApplicationInfo
    ): PhoneApps {
        val file = File(appInfo.sourceDir)

        return PhoneApps(
            appName = appInfo
                .loadLabel(context.packageManager)
                .toString(),
            packageName = packageInfo.packageName,
            icon = appInfo.loadIcon(context.packageManager),
            sizeKb = (file.length() / 1024).toInt()
        )
    }
}
