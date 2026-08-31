package com.phone.cleaner.junk.remover.storage.boost.util.states

import androidx.annotation.Keep
import com.phone.cleaner.junk.remover.storage.boost.domain.models.LargeFileEntity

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
