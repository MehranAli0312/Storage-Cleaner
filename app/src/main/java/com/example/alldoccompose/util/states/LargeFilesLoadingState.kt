package com.example.alldoccompose.util.states

import androidx.annotation.Keep
import com.example.alldoccompose.domain.models.LargeFileEntity

sealed class LargeFilesLoadingState {

    @Keep
    data object Idle : LargeFilesLoadingState()

    @Keep
    data object Loading : LargeFilesLoadingState()

    @Keep
    data class Success(val files: List<LargeFileEntity>) : LargeFilesLoadingState()

    @Keep
    data class Complete(
        val files: List<LargeFileEntity>,
        val isEmpty: Boolean = files.isEmpty(),
    ) : LargeFilesLoadingState()

    @Keep
    data class Error(val message: String) : LargeFilesLoadingState()
}
