package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppsRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProcessManagerApps
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.flow.map

class GetAppsUseCase(
    private val repository: AppsRepository
) {

    fun isUsageAccessGranted(): Boolean {
        return repository.isUsageAccessGranted()
    }

    suspend fun getUserLauncherApps(): List<AppInfo> = repository.getUserLauncherApps()

    suspend fun getUserInstalledApps(): List<AppInfo> {
        return repository.getUserInstalledApps()
    }

    suspend fun isAppInstalled(packageName: String): Boolean {
        return repository.isAppInstalled(packageName)
    }

    fun observeProcessManagerApps(): Flow<ProcessManagerApps> {
        return repository.observeRunningApps().map { runningApps ->
            ProcessManagerApps(
                installedApps = runningApps.filter { !it.isSystemApp && it.canForceStop },
                systemApps = runningApps.filter { it.isSystemApp && it.canForceStop },
                vitalApps = runningApps.filter { !it.canForceStop },
            )
        }
    }

    suspend fun getProcessManagerApps(): ProcessManagerApps {
        return observeProcessManagerApps().lastOrNull() ?: ProcessManagerApps()
    }
}
