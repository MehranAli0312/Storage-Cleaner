package com.example.alldoccompose.data.repoImpl

import com.example.alldoccompose.data.local.InstalledAppsScanner
import com.example.alldoccompose.domain.models.AppInfo
import com.example.alldoccompose.domain.repo.AppsRepository

class AppsRepositoryImpl(
    private val installedAppsScanner: InstalledAppsScanner
) : AppsRepository {

    override suspend fun getUserInstalledApps(): List<AppInfo> {
        return installedAppsScanner.getUserInstalledApps()
    }

    override suspend fun getSystemApps(): List<AppInfo> {
        return installedAppsScanner.getSystemApps()
    }

    override suspend fun getAllApps(): List<AppInfo> {
        return installedAppsScanner.getAllApps()
    }
}
