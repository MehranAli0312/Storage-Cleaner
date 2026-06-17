package com.example.alldoccompose.data.repoImpl

import com.example.alldoccompose.data.local.AppsDataSource
import com.example.alldoccompose.domain.models.PhoneApps
import com.example.alldoccompose.domain.repo.AppsRepository

class AppsRepositoryImpl(
    private val appsDataSource: AppsDataSource
) : AppsRepository {

    override suspend fun getPhoneSystemApps(): List<PhoneApps> {
        return appsDataSource.getPhoneSystemApps()
    }

    override suspend fun getInstalledApps(): List<PhoneApps> {
        return appsDataSource.getInstalledApps()
    }
}
