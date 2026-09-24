package com.phone.cleaner.junk.remover.storage.boost.domain.contact.model

import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanResult

data class ContactDeleteResult(
    val deletedIds: Set<Long>,
    val failedCount: Int,
) {
    val deletedCount: Int get() = deletedIds.size

    val isSuccess: Boolean get() = deletedCount > 0 && failedCount == 0

    fun toCleanResult(): CleanResult = CleanResult(
        deletedCount = deletedCount,
        failedCount = failedCount,
    )
}
