package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.models.PhoneApps
import com.example.alldoccompose.domain.repo.AppsRepository

class GetAppsUseCase(
    private val repository: AppsRepository
) {

    suspend fun getPhoneSystemApps(): List<PhoneApps> {
        return repository.getPhoneSystemApps()
    }

    suspend fun getInstalledApps(): List<PhoneApps> {
        return repository.getInstalledApps()
    }
}
