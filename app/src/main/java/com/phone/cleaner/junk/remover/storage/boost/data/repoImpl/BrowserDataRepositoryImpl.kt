package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.BrowserAppsScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.BrowserDataCleaner
import com.phone.cleaner.junk.remover.storage.boost.data.local.SnapshotCache
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AutomationCleanResult
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BrowserApp
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.BrowserDataRepository
import java.util.concurrent.atomic.AtomicLong

class BrowserDataRepositoryImpl(
    private val browserAppsScanner: BrowserAppsScanner,
    private val browserDataCleaner: BrowserDataCleaner,
) : BrowserDataRepository {

    private val version = AtomicLong(0L)

    private val browsers = SnapshotCache<List<BrowserApp>>(
        timeToLiveMs = SnapshotCache.FOLDER_SCAN_TTL_MS,
        isCacheable = { loaded -> loaded.isNotEmpty() },
    )

    override fun canScan(): Boolean = browserAppsScanner.canScan()

    override fun canClean(): Boolean = browserAppsScanner.canClean()

    override suspend fun scanBrowsers(): List<BrowserApp> =
        browsers.get(version.get()) { browserAppsScanner.scanBrowsers() }

    override fun invalidate() {
        version.incrementAndGet()
    }

    override suspend fun clearData(
        packageNames: List<String>,
        onProgress: (current: Int, total: Int) -> Unit,
    ): AutomationCleanResult = browserDataCleaner.clearData(packageNames, onProgress)
}
