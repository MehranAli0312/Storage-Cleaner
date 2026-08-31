package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.data

import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateDocumentGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureEmptyType
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateDocumentUiState
import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateMediaUiState

/**
 * Single place that decides what a feature card shows, for every media kind:
 *  - still scanning  → the kind's placeholder art with a progress ring
 *  - nothing found   → the same placeholder art, no ring
 *  - has results     → the first file's thumbnail for photo/video, or the kind's icon for
 *                      audio/files, which have no useful thumbnail
 */
fun homeFeatureCardState(
    type: HomeFeatureEmptyType,
    isLoading: Boolean,
    totalSizeBytes: Long,
    firstFilePath: String?,
    hasContent: Boolean = firstFilePath != null,
): HomeFeatureCardState = when {
    isLoading -> HomeFeatureCardState.Loading(type = type)
    !hasContent -> HomeFeatureCardState.Empty(type = type)
    else -> HomeFeatureCardState.Ready(
        sizeLabel = totalSizeBytes.formatStorageSize(),
        thumbnailPath = firstFilePath?.takeIf { type.usesThumbnail },
        iconRes = type.readyIconRes,
    )
}

fun duplicateGroupCardState(
    uiState: DuplicateMediaUiState,
    groups: List<DuplicateGroup>,
    emptyType: HomeFeatureEmptyType = HomeFeatureEmptyType.Photo,
): HomeFeatureCardState {
    val firstFile = groups.firstOrNull()?.files?.firstOrNull()
    return homeFeatureCardState(
        type = emptyType,
        isLoading = uiState is DuplicateMediaUiState.Loading || uiState is DuplicateMediaUiState.Idle,
        totalSizeBytes = groups.sumOf { it.totalSizeInBytes },
        firstFilePath = firstFile?.path,
        hasContent = uiState is DuplicateMediaUiState.Content && firstFile != null,
    )
}

fun duplicateMediaFilesCardState(
    uiState: DuplicateMediaUiState,
    files: List<MediaFile>,
    emptyType: HomeFeatureEmptyType = HomeFeatureEmptyType.Photo,
): HomeFeatureCardState {
    val firstFile = files.firstOrNull()
    return homeFeatureCardState(
        type = emptyType,
        isLoading = uiState is DuplicateMediaUiState.Loading || uiState is DuplicateMediaUiState.Idle,
        totalSizeBytes = files.sumOf { it.sizeInBytes },
        firstFilePath = firstFile?.path,
        hasContent = uiState is DuplicateMediaUiState.Content && firstFile != null,
    )
}

fun duplicateDocumentCardState(
    uiState: DuplicateDocumentUiState,
    groups: List<DuplicateDocumentGroup>,
): HomeFeatureCardState = homeFeatureCardState(
    type = HomeFeatureEmptyType.File,
    isLoading = uiState is DuplicateDocumentUiState.Loading,
    totalSizeBytes = groups.sumOf { it.totalSizeInBytes },
    firstFilePath = null,
    hasContent = uiState is DuplicateDocumentUiState.Content && groups.isNotEmpty(),
)
