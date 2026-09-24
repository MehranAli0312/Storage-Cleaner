package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.repo.MediaFilesRepository
import com.phone.cleaner.junk.remover.storage.boost.util.DeleteResult

class DeleteFilesUseCase(
    private val mediaFilesRepository: MediaFilesRepository,
) {
    suspend operator fun invoke(
        paths: List<String>,
        onProgress: (processed: Int) -> Unit = {},
    ): DeleteResult = mediaFilesRepository.deleteFiles(paths, onProgress)
}
