package com.example.alldoccompose.data.repoImpl

import com.example.alldoccompose.data.local.CacheFilesScanner
import com.example.alldoccompose.domain.models.JunkFile
import com.example.alldoccompose.domain.repo.CacheFilesRepository

class CacheFilesRepositoryImpl(
    private val cacheFilesScanner: CacheFilesScanner,
) : CacheFilesRepository {
    override fun scanCacheFiles(): List<JunkFile> = cacheFilesScanner.scanCacheFiles()
}
