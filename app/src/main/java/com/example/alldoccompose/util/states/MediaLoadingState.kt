package com.example.alldoccompose.util.states

import androidx.annotation.Keep
import com.example.alldoccompose.domain.models.MediaFile

sealed class MediaLoadingState {

    @Keep
    data object Idle : MediaLoadingState()

    @Keep
    data object Loading : MediaLoadingState()

    @Keep
    data class Success(val mediaFiles: List<MediaFile>) : MediaLoadingState()

    @Keep
    data class Complete(
        val mediaFiles: List<MediaFile>,
        val isEmpty: Boolean = mediaFiles.isEmpty()
    ) : MediaLoadingState()

    @Keep
    data class Error(val message: String) : MediaLoadingState()

}

fun MediaLoadingState.mediaItems(): List<MediaFile> = when (this) {
    is MediaLoadingState.Success -> mediaFiles
    is MediaLoadingState.Complete -> mediaFiles
    else -> emptyList()
}