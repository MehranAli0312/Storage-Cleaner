package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import kotlinx.coroutines.flow.Flow

interface AppsRepository {

    suspend fun getUserInstalledApps(): List<AppInfo>

    suspend fun getSystemApps(): List<AppInfo>

    fun observeRunningApps(): Flow<List<AppInfo>>

    suspend fun isAppInstalled(packageName: String): Boolean
}
