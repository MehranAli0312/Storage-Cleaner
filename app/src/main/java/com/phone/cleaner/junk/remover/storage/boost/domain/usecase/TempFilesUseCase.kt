package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.repo.TempFilesRepository

class TempFilesUseCase(
    private val tempFilesRepository: TempFilesRepository,
) {
    fun scanTempFiles() = tempFilesRepository.scanTempFiles()
}
