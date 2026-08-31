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

    /**
     * Process Manager only lists apps that are actually running: force stopped apps are
     * dropped, and [AppInfo.isRecentlyActive] filters out the ones whose stopped flag was
     * already cleared by a background restart.
     */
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
