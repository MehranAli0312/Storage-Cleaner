package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppsRepository

class GetAppsUseCase(
    private val repository: AppsRepository
) {

    suspend fun getUserLauncherApps(): List<AppInfo> = repository.getUserLauncherApps()

    suspend fun isAppInstalled(packageName: String): Boolean {
        return repository.isAppInstalled(packageName)
    }
}
