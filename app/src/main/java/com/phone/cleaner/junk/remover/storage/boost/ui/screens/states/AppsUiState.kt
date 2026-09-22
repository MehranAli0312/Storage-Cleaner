package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import androidx.annotation.Keep
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo

@Keep
sealed interface AppsUiState {

    @Keep
    data object Loading : AppsUiState

    @Keep
    data object UsageAccessRequired : AppsUiState

    @Keep
    data class Error(val message: String) : AppsUiState

    @Keep
    data class Content(val apps: List<AppInfo>) : AppsUiState
}
