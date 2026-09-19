package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.repo.ThumbnailFilesRepository

class ThumbnailFilesUseCase(
    private val thumbnailFilesRepository: ThumbnailFilesRepository,
) {
    fun scanThumbnailFiles() = thumbnailFilesRepository.scanThumbnailFiles()
}
