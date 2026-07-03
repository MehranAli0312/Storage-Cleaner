package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.repo.CacheFilesRepository

class CacheFilesUseCase(
    private val cacheFilesRepository: CacheFilesRepository,
) {
    fun scanCacheFiles() = cacheFilesRepository.scanCacheFiles()
}
