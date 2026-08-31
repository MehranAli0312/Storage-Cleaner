package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.repo.CacheFilesRepository

class CacheFilesUseCase(
    private val cacheFilesRepository: CacheFilesRepository,
) {
    fun scanCacheFiles() = cacheFilesRepository.scanCacheFiles()
}
