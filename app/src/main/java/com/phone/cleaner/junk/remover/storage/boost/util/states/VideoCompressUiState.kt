package com.phone.cleaner.junk.remover.storage.boost.util.states

import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile

data class CompressedVideo(
    val original: MediaFile,
    val compressedPath: String,
    val compressedSizeBytes: Long,
)

sealed class VideoCompressUiState {
    data object Idle : VideoCompressUiState()
    data class Compressing(val progress: Int = 0) : VideoCompressUiState()
    data class Ready(val video: CompressedVideo) : VideoCompressUiState()
    data class Saving(val video: CompressedVideo) : VideoCompressUiState()
    data object Saved : VideoCompressUiState()
    data class Error(val message: String) : VideoCompressUiState()
}

const val COMPRESS_PROGRESS_COMPLETE = 100

fun VideoCompressUiState.compressProgressPercent(): Int? = when (this) {
    is VideoCompressUiState.Compressing -> progress
    is VideoCompressUiState.Ready -> COMPRESS_PROGRESS_COMPLETE
    else -> null
}

fun VideoCompressUiState.activeCompressedVideo(): CompressedVideo? = when (this) {
    is VideoCompressUiState.Ready -> video
    is VideoCompressUiState.Saving -> video
    else -> null
}
