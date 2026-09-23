package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.data

import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.PhotoGroupSummary
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureEmptyType
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateMediaUiState

fun duplicateGroupCardState(
    uiState: DuplicateMediaUiState,
    groups: List<DuplicateGroup> = uiState.contentGroups(),
    emptyType: HomeFeatureEmptyType = HomeFeatureEmptyType.Photo,
    cachedSummary: PhotoGroupSummary? = null,
): HomeFeatureCardState = when (uiState) {
    is DuplicateMediaUiState.Idle,
    is DuplicateMediaUiState.Loading,
    -> cachedSummary?.let { summary -> summaryCardState(emptyType, summary) }
        ?: HomeFeatureCardState.Loading(type = emptyType)

    is DuplicateMediaUiState.PermissionRequired -> HomeFeatureCardState.Locked(type = emptyType)

    is DuplicateMediaUiState.Error -> HomeFeatureCardState.Retry(type = emptyType)

    is DuplicateMediaUiState.Content -> scannedCardState(
        type = emptyType,
        itemCount = groups.sumOf { it.count },
        totalSizeBytes = groups.sumOf { it.totalSizeInBytes },
        firstFilePath = groups.firstNotNullOfOrNull { it.files.firstOrNull() }?.path,
    )
}

private fun summaryCardState(
    type: HomeFeatureEmptyType,
    summary: PhotoGroupSummary,
): HomeFeatureCardState = scannedCardState(
    type = type,
    itemCount = summary.itemCount,
    totalSizeBytes = summary.totalSizeBytes,
    firstFilePath = summary.thumbnailPath,
)

private fun scannedCardState(
    type: HomeFeatureEmptyType,
    itemCount: Int,
    totalSizeBytes: Long,
    firstFilePath: String?,
): HomeFeatureCardState = if (itemCount == 0) {
    HomeFeatureCardState.Empty(type = type)
} else {
    HomeFeatureCardState.Ready(
        sizeLabel = totalSizeBytes.formatStorageSize(),
        itemCount = itemCount,
        thumbnailPath = firstFilePath?.takeIf { type.usesThumbnail },
        iconRes = type.readyIconRes,
    )
}

private fun DuplicateMediaUiState.contentGroups(): List<DuplicateGroup> =
    (this as? DuplicateMediaUiState.Content)?.groups.orEmpty()
