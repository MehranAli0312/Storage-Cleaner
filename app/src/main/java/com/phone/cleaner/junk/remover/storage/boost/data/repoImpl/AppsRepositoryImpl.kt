package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.InstalledAppsScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.PackageChangeVersionTracker
import com.phone.cleaner.junk.remover.storage.boost.data.local.SnapshotCache
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class AppsRepositoryImpl(
    private val installedAppsScanner: InstalledAppsScanner,
    private val packageChangeVersionTracker: PackageChangeVersionTracker,
) : AppsRepository {

    private val apps = SnapshotCache<List<AppInfo>>(
        isCacheable = { loaded -> loaded.isNotEmpty() },
    )

    override fun isUsageAccessGranted(): Boolean = installedAppsScanner.isUsageAccessGranted()

    override suspend fun getUserLauncherApps(): List<AppInfo> = installedAppsScanner.scanUserLauncherApps()

    override suspend fun getUserInstalledApps(): List<AppInfo> =
        snapshot().filter { it.isLauncherApp && !it.isSystemApp }

    override suspend fun getAllApps(): List<AppInfo> = snapshot()

    override fun observeRunningApps(): Flow<List<AppInfo>> = flow {
        emit(snapshot().filter { it.isRecentlyActive && !it.isForceStopped })
    }

    override suspend fun isAppInstalled(packageName: String): Boolean =
        installedAppsScanner.isAppInstalled(packageName)

    private suspend fun snapshot(): List<AppInfo> {
        if (!isUsageAccessGranted()) return emptyList()

        return apps.get(packageChangeVersionTracker.version) {
            installedAppsScanner.scanInstalledApps()
        }
    }
}
