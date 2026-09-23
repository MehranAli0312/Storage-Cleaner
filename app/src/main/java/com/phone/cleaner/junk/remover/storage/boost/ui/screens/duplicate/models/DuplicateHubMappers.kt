package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models

import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateDocumentUiState
import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateMediaUiState

private fun foundStatus(groupCount: Int, extraCopies: Int, reclaimableBytes: Long): DuplicateCategoryStatus =
    if (groupCount == 0) {
        DuplicateCategoryStatus.Clean
    } else {
        DuplicateCategoryStatus.Found(groupCount, extraCopies, reclaimableBytes)
    }

internal fun DuplicateMediaUiState.toCategoryStatus(): DuplicateCategoryStatus = when (this) {
    DuplicateMediaUiState.Idle, DuplicateMediaUiState.Loading -> DuplicateCategoryStatus.Scanning
    DuplicateMediaUiState.PermissionRequired -> DuplicateCategoryStatus.Locked
    is DuplicateMediaUiState.Error -> DuplicateCategoryStatus.Failed
    is DuplicateMediaUiState.Content -> {
        val items = groups.toMediaGroupItems()
        foundStatus(
            groupCount = items.size,
            extraCopies = items.sumOf { it.others.size },
            reclaimableBytes = items.sumOf { it.reclaimableBytes },
        )
    }
}

internal fun DuplicateDocumentUiState.toCategoryStatus(): DuplicateCategoryStatus = when (this) {
    DuplicateDocumentUiState.Loading -> DuplicateCategoryStatus.Scanning
    DuplicateDocumentUiState.PermissionRequired -> DuplicateCategoryStatus.Locked
    is DuplicateDocumentUiState.Error -> DuplicateCategoryStatus.Failed
    is DuplicateDocumentUiState.Content -> {
        val items = groups.toFileCopyGroups()
        foundStatus(
            groupCount = items.size,
            extraCopies = items.sumOf { it.others.size },
            reclaimableBytes = items.sumOf { it.reclaimableBytes },
        )
    }
}
