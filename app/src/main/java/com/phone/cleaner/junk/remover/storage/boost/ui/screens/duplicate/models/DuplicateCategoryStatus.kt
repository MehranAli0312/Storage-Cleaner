package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models

internal sealed interface DuplicateCategoryStatus {
    data object Scanning : DuplicateCategoryStatus
    data object Locked : DuplicateCategoryStatus
    data object Failed : DuplicateCategoryStatus
    data object Clean : DuplicateCategoryStatus
    data class Found(
        val groupCount: Int,
        val extraCopies: Int,
        val reclaimableBytes: Long,
    ) : DuplicateCategoryStatus
}
