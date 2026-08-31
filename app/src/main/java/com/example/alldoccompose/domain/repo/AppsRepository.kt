package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.AppInfo

interface AppsRepository {

    suspend fun getUserInstalledApps(): List<AppInfo>

    suspend fun getSystemApps(): List<AppInfo>

    suspend fun getAllApps(): List<AppInfo>
}
