package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.models.AppInfo
import com.example.alldoccompose.domain.repo.AppsRepository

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
