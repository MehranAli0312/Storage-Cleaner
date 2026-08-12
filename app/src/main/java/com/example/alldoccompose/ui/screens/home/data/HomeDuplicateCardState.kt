package com.example.alldoccompose.ui.screens.home.data

import androidx.annotation.DrawableRes
import com.example.alldoccompose.domain.models.DuplicateDocumentGroup
import com.example.alldoccompose.domain.models.DuplicateGroup
import com.example.alldoccompose.domain.models.MediaFile
import com.example.alldoccompose.ui.screens.home.models.HomeFeatureCardState
import com.example.alldoccompose.ui.screens.home.models.HomeFeatureEmptyType
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.util.states.DuplicateDocumentUiState
import com.example.alldoccompose.util.states.DuplicateMediaUiState

fun duplicateGroupCardState(
    uiState: DuplicateMediaUiState,
    groups: List<DuplicateGroup>,
    emptyType: HomeFeatureEmptyType = HomeFeatureEmptyType.Photo,
    @DrawableRes fallbackIconRes: Int? = null,
): HomeFeatureCardState {
    return when (uiState) {
        is DuplicateMediaUiState.Loading,
        is DuplicateMediaUiState.Idle,
            -> HomeFeatureCardState.Loading(type = emptyType)

        is DuplicateMediaUiState.Content -> {
            val firstFile = groups.firstOrNull()?.files?.firstOrNull()
            if (firstFile == null) {
                HomeFeatureCardState.Empty(type = emptyType)
            } else {
                HomeFeatureCardState.Ready(
                    sizeLabel = groups.sumOf { it.totalSizeInBytes }.formatStorageSize(),
                    thumbnailPath = firstFile.path.takeIf { fallbackIconRes == null },
                    iconRes = fallbackIconRes,
                )
            }
        }

        else -> HomeFeatureCardState.Empty(type = emptyType)
    }
}

fun duplicateMediaFilesCardState(
    uiState: DuplicateMediaUiState,
    files: List<MediaFile>,
    emptyType: HomeFeatureEmptyType = HomeFeatureEmptyType.Photo,
    @DrawableRes fallbackIconRes: Int? = null,
): HomeFeatureCardState {
    return when (uiState) {
        is DuplicateMediaUiState.Loading,
        is DuplicateMediaUiState.Idle,
            -> HomeFeatureCardState.Loading(type = emptyType)

        is DuplicateMediaUiState.Content -> {
            val firstFile = files.firstOrNull()
            if (firstFile == null) {
                HomeFeatureCardState.Empty(type = emptyType)
            } else {
                HomeFeatureCardState.Ready(
                    sizeLabel = files.sumOf { it.sizeInBytes }.formatStorageSize(),
                    thumbnailPath = firstFile.path.takeIf { fallbackIconRes == null },
                    iconRes = fallbackIconRes,
                )
            }
        }

        else -> HomeFeatureCardState.Empty(type = emptyType)
    }
}

fun duplicateDocumentCardState(
    uiState: DuplicateDocumentUiState,
    groups: List<DuplicateDocumentGroup>,
    @DrawableRes iconRes: Int,
): HomeFeatureCardState {
    return when (uiState) {
        is DuplicateDocumentUiState.Loading -> HomeFeatureCardState.Loading(type = HomeFeatureEmptyType.File)

        is DuplicateDocumentUiState.Content -> {
            if (groups.isEmpty()) {
                HomeFeatureCardState.Empty(type = HomeFeatureEmptyType.File)
            } else {
                HomeFeatureCardState.Ready(
                    sizeLabel = groups.sumOf { it.totalSizeInBytes }.formatStorageSize(),
                    iconRes = iconRes,
                )
            }
        }

        else -> HomeFeatureCardState.Empty(type = HomeFeatureEmptyType.File)
    }
}
