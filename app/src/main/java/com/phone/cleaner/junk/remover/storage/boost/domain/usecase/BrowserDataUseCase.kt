package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.BrowserApp
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.BrowserDataRepository

class BrowserDataUseCase(
    private val browserDataRepository: BrowserDataRepository,
) {
    fun canScan() = browserDataRepository.canScan()

    fun canClean() = browserDataRepository.canClean()

    suspend fun scanBrowsers(): List<BrowserApp> = browserDataRepository.scanBrowsers()

    fun invalidate() = browserDataRepository.invalidate()

    suspend fun clearData(
        packageNames: List<String>,
        onProgress: (current: Int, total: Int) -> Unit,
    ) = browserDataRepository.clearData(packageNames, onProgress)
}
