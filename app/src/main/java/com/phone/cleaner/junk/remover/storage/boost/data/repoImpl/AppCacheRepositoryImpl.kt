package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.AppCacheCleaner
import com.phone.cleaner.junk.remover.storage.boost.data.local.AppCacheScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.SnapshotCache
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppCache
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AutomationCleanResult
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppCacheRepository
import java.util.concurrent.atomic.AtomicLong

class AppCacheRepositoryImpl(
    private val appCacheScanner: AppCacheScanner,
    private val appCacheCleaner: AppCacheCleaner,
) : AppCacheRepository {

    private val version = AtomicLong(0L)

    private val caches = SnapshotCache<List<AppCache>>(
        timeToLiveMs = SnapshotCache.FOLDER_SCAN_TTL_MS,
        isCacheable = { loaded -> loaded.isNotEmpty() },
    )

    override fun canScan(): Boolean = appCacheScanner.canScan()

    override fun canClean(): Boolean = appCacheScanner.canClean()

    override suspend fun scanAppCaches(): List<AppCache> =
        caches.get(version.get()) { appCacheScanner.scanAppCaches() }

    override fun invalidate() {
        version.incrementAndGet()
    }

    override suspend fun clearCaches(
        packageNames: List<String>,
        onProgress: (current: Int, total: Int) -> Unit,
    ): AutomationCleanResult = appCacheCleaner.clearCaches(packageNames, onProgress)
}
