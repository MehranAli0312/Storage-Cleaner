package com.example.alldoccompose.data.repoImpl

import com.example.alldoccompose.data.local.PhoneAppsScanner
import com.example.alldoccompose.domain.models.PhoneApps
import com.example.alldoccompose.domain.repo.AppsRepository

class AppsRepositoryImpl(
    private val phoneAppsScanner: PhoneAppsScanner
) : AppsRepository {

    override suspend fun getPhoneSystemApps(): List<PhoneApps> {
        return phoneAppsScanner.getPhoneSystemApps()
    }

    override suspend fun getInstalledApps(): List<PhoneApps> {
        return phoneAppsScanner.getInstalledApps()
    }
}
