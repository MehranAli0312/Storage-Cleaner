package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.InstalledAppsScanner
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppsRepository

class AppsRepositoryImpl(
    private val installedAppsScanner: InstalledAppsScanner,
) : AppsRepository {

    override suspend fun getUserLauncherApps(): List<AppInfo> = installedAppsScanner.scanUserLauncherApps()

    override suspend fun isAppInstalled(packageName: String): Boolean =
        installedAppsScanner.isAppInstalled(packageName)
}
