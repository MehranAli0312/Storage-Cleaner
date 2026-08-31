package com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.data

import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.LargeFileEntity
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.util.states.LargeFilesLoadingState
import com.phone.cleaner.junk.remover.storage.boost.util.states.MediaLoadingState

internal fun MediaLoadingState.mediaItems(): List<MediaFile> = when (this) {
    is MediaLoadingState.Success -> mediaFiles
    is MediaLoadingState.Complete -> mediaFiles
    else -> emptyList()
}

internal fun MediaLoadingState.isLoading(): Boolean =
    this is MediaLoadingState.Loading || this is MediaLoadingState.Idle

internal fun LargeFilesLoadingState.largeFileItems(): List<LargeFileEntity> = when (this) {
    is LargeFilesLoadingState.Success -> files
    is LargeFilesLoadingState.Complete -> files
    else -> emptyList()
}

internal fun LargeFilesLoadingState.isLoading(): Boolean =
    this is LargeFilesLoadingState.Loading || this is LargeFilesLoadingState.Idle

internal fun largeFileIconRes(extension: String, mimeType: String?): Int = when {
    extension == "pdf" -> R.drawable.ic_pdf
    extension in listOf("doc", "docx") -> R.drawable.ic_doc
    extension in listOf("xls", "xlsx") -> R.drawable.ic_xl
    extension in listOf("ppt", "pptx") -> R.drawable.ic_ppt
    extension == "txt" -> R.drawable.ic_text
    extension in listOf("zip", "rar", "7z", "gz", "tar", "bz2") -> R.drawable.ic_text
    extension == "apk" -> R.drawable.ic_apk_cache
    extension in listOf("mp3", "m4a", "aac", "wav", "ogg", "flac", "opus", "wma") -> R.drawable.ic_audio
    mimeType?.startsWith("audio/") == true -> R.drawable.ic_audio
    else -> R.drawable.ic_text
}
