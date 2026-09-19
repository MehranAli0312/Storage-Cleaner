package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.ThumbnailFilesScanner
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.ThumbnailFilesRepository

class ThumbnailFilesRepositoryImpl(
    private val thumbnailFilesScanner: ThumbnailFilesScanner,
) : ThumbnailFilesRepository {
    override fun scanThumbnailFiles(): List<JunkFile> = thumbnailFilesScanner.scanThumbnailFiles()
}
