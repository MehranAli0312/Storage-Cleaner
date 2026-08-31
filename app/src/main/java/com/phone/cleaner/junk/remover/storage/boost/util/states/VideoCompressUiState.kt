package com.phone.cleaner.junk.remover.storage.boost.util.states

import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile

data class CompressedVideo(
    val original: MediaFile,
    val compressedPath: String,
    val compressedSizeBytes: Long,
)

sealed class VideoCompressUiState {
    data object Idle : VideoCompressUiState()
    data object Compressing : VideoCompressUiState()
    data class Ready(val video: CompressedVideo) : VideoCompressUiState()
    data class Saving(val video: CompressedVideo) : VideoCompressUiState()
    data object Saved : VideoCompressUiState()
    data class Error(val message: String) : VideoCompressUiState()
}

fun VideoCompressUiState.activeCompressedVideo(): CompressedVideo? = when (this) {
    is VideoCompressUiState.Ready -> video
    is VideoCompressUiState.Saving -> video
    else -> null
}
