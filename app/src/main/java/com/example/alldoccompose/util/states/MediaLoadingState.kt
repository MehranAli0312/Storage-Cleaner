package com.example.alldoccompose.util.states

import androidx.annotation.Keep
import com.example.alldoccompose.domain.models.MediaFilesEntity

sealed class MediaLoadingState {

    @Keep
    data object Idle : MediaLoadingState()

    @Keep
    data object Loading : MediaLoadingState()

    @Keep
    data class Success(val mediaFiles: List<MediaFilesEntity>) : MediaLoadingState()

    @Keep
    data class Complete(
        val mediaFiles: List<MediaFilesEntity>,
        val isEmpty: Boolean = mediaFiles.isEmpty()
    ) : MediaLoadingState()

    @Keep
    data class Error(val message: String) : MediaLoadingState()

}