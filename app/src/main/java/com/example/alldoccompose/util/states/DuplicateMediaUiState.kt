package com.example.alldoccompose.util.states

import androidx.annotation.Keep
import com.example.alldoccompose.domain.models.DuplicateGroup

sealed interface DuplicateMediaUiState {

    @Keep
    data object Idle : DuplicateMediaUiState

    @Keep
    data object Loading : DuplicateMediaUiState

    @Keep
    data class Content(val groups: List<DuplicateGroup>) : DuplicateMediaUiState {
        val isEmpty: Boolean get() = groups.isEmpty()
    }

    @Keep
    data class Error(val message: String) : DuplicateMediaUiState

    @Keep
    data object PermissionRequired : DuplicateMediaUiState
}
