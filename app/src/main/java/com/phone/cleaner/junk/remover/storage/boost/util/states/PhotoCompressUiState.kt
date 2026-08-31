package com.phone.cleaner.junk.remover.storage.boost.util.states

import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile

data class CompressedPhoto(
    val original: MediaFile,
    val compressedPath: String,
    val compressedSizeBytes: Long,
)

sealed class PhotoCompressUiState {
    data object Idle : PhotoCompressUiState()
    data object Compressing : PhotoCompressUiState()
    data class Ready(val photo: CompressedPhoto) : PhotoCompressUiState()
    data class Saving(val photo: CompressedPhoto) : PhotoCompressUiState()
    data object Saved : PhotoCompressUiState()
    data class Error(val message: String) : PhotoCompressUiState()
}

fun PhotoCompressUiState.activeCompressedPhoto(): CompressedPhoto? = when (this) {
    is PhotoCompressUiState.Ready -> photo
    is PhotoCompressUiState.Saving -> photo
    else -> null
}
