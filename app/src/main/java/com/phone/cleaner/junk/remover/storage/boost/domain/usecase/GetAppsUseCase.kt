package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppsRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProcessManagerApps

class GetAppsUseCase(
    private val repository: AppsRepository
) {

    suspend fun getUserInstalledApps(): List<AppInfo> {
        return repository.getUserInstalledApps()
    }

    suspend fun getSystemApps(): List<AppInfo> {
        return repository.getSystemApps()
    }

    suspend fun isAppInstalled(packageName: String): Boolean {
        return repository.isAppInstalled(packageName)
    }

    suspend fun getProcessManagerApps(): ProcessManagerApps {
        val runningApps = repository.getAllApps()
            .filter { !it.isForceStopped && it.isRecentlyActive }
        return ProcessManagerApps(
            installedApps = runningApps.filter { !it.isSystemApp && it.canForceStop },
            systemApps = runningApps.filter { it.isSystemApp && it.canForceStop },
            vitalApps = runningApps.filter { !it.canForceStop },
        )
    }
}
