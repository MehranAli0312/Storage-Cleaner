package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models

import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AllDocumentEntity
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateDocumentGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models.FileTypeStyle
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models.style
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DAmberEnd
import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateDocumentUiState
import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateMediaUiState
import java.io.File

private val AudioStyle = FileTypeStyle(
    titleRes = R.string.audio,
    glyphRes = R.drawable.ic_wa_glyph_audio,
    palette = Icon3DPalette.Amber,
    accent = Icon3DAmberEnd,
)

private fun folderOf(path: String): String? = File(path).parentFile?.name?.takeIf { it.isNotBlank() }

private fun String.shortDateLabel(): String = substringBefore(' ').ifBlank { this }

private fun MediaFile.toCopy() = DuplicateCopy(
    path = path,
    name = name,
    folderName = folderOf(path),
    sizeInBytes = sizeInBytes,
    dateLabel = readableDate.shortDateLabel(),
)

private fun AllDocumentEntity.toCopy() = DuplicateCopy(
    path = path,
    name = name,
    folderName = folderOf(path),
    sizeInBytes = sizeInBytes,
    dateLabel = readableDate.shortDateLabel(),
)

private fun buildGroup(copies: List<DuplicateCopy>, style: FileTypeStyle): DuplicateCopyGroupItem? {
    val best = copies.maxByOrNull { it.sizeInBytes } ?: return null
    val others = copies.filter { it.path != best.path }
    return DuplicateCopyGroupItem(
        best = best,
        others = others,
        style = style,
        totalBytes = copies.sumOf { it.sizeInBytes },
        reclaimableBytes = others.sumOf { it.sizeInBytes },
    )
}

internal fun List<DuplicateGroup>.toAudioCopyGroups(): List<DuplicateCopyGroupItem> =
    mapNotNull { group -> buildGroup(group.files.map { it.toCopy() }, AudioStyle) }
        .sortedByDescending { it.reclaimableBytes }

internal fun List<DuplicateDocumentGroup>.toFileCopyGroups(): List<DuplicateCopyGroupItem> =
    mapNotNull { group ->
        val type = group.files.firstOrNull()?.documentType ?: return@mapNotNull null
        buildGroup(group.files.map { it.toCopy() }, type.style)
    }.sortedByDescending { it.reclaimableBytes }

internal fun DuplicateMediaUiState.toAudioScreenState(): DuplicateCopyScreenState = when (this) {
    DuplicateMediaUiState.Idle, DuplicateMediaUiState.Loading -> DuplicateCopyScreenState.Loading
    DuplicateMediaUiState.PermissionRequired -> DuplicateCopyScreenState.PermissionRequired
    is DuplicateMediaUiState.Error -> DuplicateCopyScreenState.Error(message)
    is DuplicateMediaUiState.Content -> DuplicateCopyScreenState.Content(groups.toAudioCopyGroups())
}

internal fun DuplicateDocumentUiState.toFileScreenState(): DuplicateCopyScreenState = when (this) {
    DuplicateDocumentUiState.Loading -> DuplicateCopyScreenState.Loading
    DuplicateDocumentUiState.PermissionRequired -> DuplicateCopyScreenState.PermissionRequired
    is DuplicateDocumentUiState.Error -> DuplicateCopyScreenState.Error(message)
    is DuplicateDocumentUiState.Content -> DuplicateCopyScreenState.Content(groups.toFileCopyGroups())
}
