package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanableItem
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.CleanJunkFilesRepository

class CleanSelectedJunkUseCase(
    private val cleanJunkFilesRepository: CleanJunkFilesRepository,
) {
    fun deleteFiles(
        items: List<CleanableItem>,
        onProgress: (current: Int, total: Int) -> Unit,
    ) = cleanJunkFilesRepository.deleteFiles(items, onProgress)
}
