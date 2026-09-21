package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.AppCacheCleaner
import com.phone.cleaner.junk.remover.storage.boost.data.local.AppCacheScanner
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppCache
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AutomationCleanResult
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppCacheRepository

class AppCacheRepositoryImpl(
    private val appCacheScanner: AppCacheScanner,
    private val appCacheCleaner: AppCacheCleaner,
) : AppCacheRepository {
    override fun canScan(): Boolean = appCacheScanner.canScan()

    override fun canClean(): Boolean = appCacheScanner.canClean()

    override fun scanAppCaches(): List<AppCache> = appCacheScanner.scanAppCaches()

    override suspend fun clearCaches(
        packageNames: List<String>,
        onProgress: (current: Int, total: Int) -> Unit,
    ): AutomationCleanResult = appCacheCleaner.clearCaches(packageNames, onProgress)
}
