package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo

interface AppsRepository {

    suspend fun getUserLauncherApps(): List<AppInfo>

    suspend fun isAppInstalled(packageName: String): Boolean
}
