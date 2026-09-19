package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.InstalledAppsScanner
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppsRepository
import kotlinx.coroutines.flow.Flow

class AppsRepositoryImpl(
    private val installedAppsScanner: InstalledAppsScanner
) : AppsRepository {

    override suspend fun getUserInstalledApps(): List<AppInfo> {
        return installedAppsScanner.getUserInstalledApps()
    }

    override suspend fun getSystemApps(): List<AppInfo> {
        return installedAppsScanner.getSystemApps()
    }

    override fun observeRunningApps(): Flow<List<AppInfo>> {
        return installedAppsScanner.observeRunningApps()
    }

    override suspend fun isAppInstalled(packageName: String): Boolean {
        return installedAppsScanner.isAppInstalled(packageName)
    }
}
