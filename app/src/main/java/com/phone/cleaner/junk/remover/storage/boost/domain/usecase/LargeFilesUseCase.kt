package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.repo.LargeFilesRepository

class LargeFilesUseCase(
    private val largeFilesRepository: LargeFilesRepository
) {
    fun getLargeFiles() = largeFilesRepository.getLargeFiles()
}
