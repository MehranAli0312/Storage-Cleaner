package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.data

import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateDocumentGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateGroup
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureEmptyType
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateDocumentUiState
import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateMediaUiState

fun homeFeatureCardState(
    type: HomeFeatureEmptyType,
    isLoading: Boolean,
    totalSizeBytes: Long,
    firstFilePath: String?,
    itemCount: Int = 0,
    hasContent: Boolean = firstFilePath != null,
): HomeFeatureCardState = when {
    isLoading -> HomeFeatureCardState.Loading(type = type)
    !hasContent -> HomeFeatureCardState.Empty(type = type)
    else -> HomeFeatureCardState.Ready(
        sizeLabel = totalSizeBytes.formatStorageSize(),
        itemCount = itemCount,
        thumbnailPath = firstFilePath?.takeIf { type.usesThumbnail },
        iconRes = type.readyIconRes,
    )
}

fun duplicateGroupCardState(
    uiState: DuplicateMediaUiState,
    groups: List<DuplicateGroup> = uiState.contentGroups(),
    emptyType: HomeFeatureEmptyType = HomeFeatureEmptyType.Photo,
): HomeFeatureCardState {
    val firstFile = groups.firstOrNull()?.files?.firstOrNull()
    return homeFeatureCardState(
        type = emptyType,
        isLoading = uiState is DuplicateMediaUiState.Loading || uiState is DuplicateMediaUiState.Idle,
        totalSizeBytes = groups.sumOf { it.totalSizeInBytes },
        firstFilePath = firstFile?.path,
        itemCount = groups.sumOf { it.count },
        hasContent = uiState is DuplicateMediaUiState.Content && firstFile != null,
    )
}

fun duplicateMediaFilesCardState(
    uiState: DuplicateMediaUiState,
    emptyType: HomeFeatureEmptyType = HomeFeatureEmptyType.Photo,
): HomeFeatureCardState {
    val groups = uiState.contentGroups()
    val firstFile = groups.firstNotNullOfOrNull { it.files.firstOrNull() }
    return homeFeatureCardState(
        type = emptyType,
        isLoading = uiState is DuplicateMediaUiState.Loading || uiState is DuplicateMediaUiState.Idle,
        totalSizeBytes = groups.sumOf { it.totalSizeInBytes },
        firstFilePath = firstFile?.path,
        itemCount = groups.sumOf { it.count },
        hasContent = uiState is DuplicateMediaUiState.Content && firstFile != null,
    )
}

private fun DuplicateMediaUiState.contentGroups(): List<DuplicateGroup> =
    (this as? DuplicateMediaUiState.Content)?.groups.orEmpty()

fun duplicateDocumentCardState(
    uiState: DuplicateDocumentUiState,
    groups: List<DuplicateDocumentGroup>,
): HomeFeatureCardState = homeFeatureCardState(
    type = HomeFeatureEmptyType.File,
    isLoading = uiState is DuplicateDocumentUiState.Loading,
    totalSizeBytes = groups.sumOf { it.totalSizeInBytes },
    firstFilePath = null,
    itemCount = groups.sumOf { it.count },
    hasContent = uiState is DuplicateDocumentUiState.Content && groups.isNotEmpty(),
)
