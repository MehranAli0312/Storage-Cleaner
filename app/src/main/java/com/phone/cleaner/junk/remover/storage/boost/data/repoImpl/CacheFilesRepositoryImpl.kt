package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.CacheFilesScanner
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.CacheFilesRepository

class CacheFilesRepositoryImpl(
    private val cacheFilesScanner: CacheFilesScanner,
) : CacheFilesRepository {
    override fun scanCacheFiles(): List<JunkFile> = cacheFilesScanner.scanCacheFiles()
}
