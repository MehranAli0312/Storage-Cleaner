package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.data

import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.domain.models.PhotoGroupSummary
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models.CompressDashboardKind
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models.CompressDashboardCardState
import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateMediaUiState

fun compressDashboardCardState(
    kind: CompressDashboardKind,
    uiState: DuplicateMediaUiState,
    cachedSummary: PhotoGroupSummary?,
): CompressDashboardCardState = when (uiState) {
    is DuplicateMediaUiState.Idle,
    is DuplicateMediaUiState.Loading,
    -> cachedSummary?.toCardState(kind)
        ?: CompressDashboardCardState.Loading(kind)

    is DuplicateMediaUiState.PermissionRequired -> CompressDashboardCardState.Locked(kind)

    is DuplicateMediaUiState.Error -> CompressDashboardCardState.Retry(kind)

    is DuplicateMediaUiState.Content -> scannedCardState(
        kind = kind,
        itemCount = uiState.groups.sumOf { it.count },
        totalSizeBytes = uiState.groups.sumOf { it.totalSizeInBytes },
        thumbnailPath = uiState.groups.firstNotNullOfOrNull { it.files.firstOrNull() }?.path,
    )
}

fun DuplicateMediaUiState.compressFiles(): List<MediaFile> =
    (this as? DuplicateMediaUiState.Content)?.groups?.flatMap { it.files }.orEmpty()

private fun PhotoGroupSummary.toCardState(
    kind: CompressDashboardKind,
): CompressDashboardCardState = scannedCardState(
    kind = kind,
    itemCount = itemCount,
    totalSizeBytes = totalSizeBytes,
    thumbnailPath = thumbnailPath,
)

private fun scannedCardState(
    kind: CompressDashboardKind,
    itemCount: Int,
    totalSizeBytes: Long,
    thumbnailPath: String?,
): CompressDashboardCardState = if (itemCount == 0) {
    CompressDashboardCardState.Empty(kind)
} else {
    CompressDashboardCardState.Ready(
        kind = kind,
        itemCount = itemCount,
        totalSizeBytes = totalSizeBytes,
        thumbnailPath = thumbnailPath,
    )
}
