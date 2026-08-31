package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppsRepository

class GetAppsUseCase(
    private val repository: AppsRepository
) {

    suspend fun getUserInstalledApps(): List<AppInfo> {
        return repository.getUserInstalledApps()
    }

    suspend fun getSystemApps(): List<AppInfo> {
        return repository.getSystemApps()
    }
}
