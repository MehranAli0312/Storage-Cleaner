package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppCache
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppCacheRepository

class AppCacheUseCase(
    private val appCacheRepository: AppCacheRepository,
) {
    fun canScan() = appCacheRepository.canScan()

    fun canClean() = appCacheRepository.canClean()

    suspend fun scanAppCaches(): List<AppCache> = appCacheRepository.scanAppCaches()

    fun invalidate() = appCacheRepository.invalidate()

    suspend fun clearCaches(
        packageNames: List<String>,
        onProgress: (current: Int, total: Int) -> Unit,
    ) = appCacheRepository.clearCaches(packageNames, onProgress)
}
