package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.repo.CleanJunkFilesRepository

class CleanSelectedJunkUseCase(
    private val cleanJunkFilesRepository: CleanJunkFilesRepository,
) {
    fun deleteFiles(paths: List<String>) = cleanJunkFilesRepository.deleteFiles(paths)
}
