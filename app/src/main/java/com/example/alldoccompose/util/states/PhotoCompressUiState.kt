package com.example.alldoccompose.util.states

import com.example.alldoccompose.domain.models.MediaFile

data class CompressedPhoto(
    val original: MediaFile,
    val compressedPath: String,
    val compressedSizeBytes: Long,
)

sealed class PhotoCompressUiState {
    data object Idle : PhotoCompressUiState()
    data object Compressing : PhotoCompressUiState()
    data class Ready(val photos: List<CompressedPhoto>) : PhotoCompressUiState()
    data class Saving(val photos: List<CompressedPhoto>) : PhotoCompressUiState()
    data object Saved : PhotoCompressUiState()
    data class Error(val message: String) : PhotoCompressUiState()
}
