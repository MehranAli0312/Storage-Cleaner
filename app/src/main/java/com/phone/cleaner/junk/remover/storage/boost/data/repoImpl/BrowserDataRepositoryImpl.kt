package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.BrowserAppsScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.BrowserDataCleaner
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AutomationCleanResult
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BrowserApp
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.BrowserDataRepository

class BrowserDataRepositoryImpl(
    private val browserAppsScanner: BrowserAppsScanner,
    private val browserDataCleaner: BrowserDataCleaner,
) : BrowserDataRepository {
    override fun canScan(): Boolean = browserAppsScanner.canScan()

    override fun canClean(): Boolean = browserAppsScanner.canClean()

    override fun scanBrowsers(): List<BrowserApp> = browserAppsScanner.scanBrowsers()

    override suspend fun clearData(
        packageNames: List<String>,
        onProgress: (current: Int, total: Int) -> Unit,
    ): AutomationCleanResult = browserDataCleaner.clearData(packageNames, onProgress)
}
