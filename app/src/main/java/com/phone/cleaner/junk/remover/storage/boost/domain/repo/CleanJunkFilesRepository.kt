package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanResult
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanableItem

interface CleanJunkFilesRepository {
    fun deleteFiles(
        items: List<CleanableItem>,
        onProgress: (current: Int, total: Int) -> Unit,
    ): CleanResult
}
