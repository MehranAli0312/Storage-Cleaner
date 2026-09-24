package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.CleanJunkFilesDeleter
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanResult
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanableItem
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.CleanJunkFilesRepository

class CleanJunkFilesRepositoryImpl(
    private val cleanJunkFilesDeleter: CleanJunkFilesDeleter,
) : CleanJunkFilesRepository {
    override fun deleteFiles(
        items: List<CleanableItem>,
        onProgress: (current: Int, total: Int) -> Unit,
    ): CleanResult =
        cleanJunkFilesDeleter.deleteFiles(items, onProgress)
}
