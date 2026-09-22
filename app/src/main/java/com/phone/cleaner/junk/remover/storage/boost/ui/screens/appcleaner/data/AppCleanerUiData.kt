package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.data

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppsUiState

internal fun AppsUiState.appItems(): List<AppInfo> = when (this) {
    is AppsUiState.Content -> apps
    is AppsUiState.Loading,
    is AppsUiState.UsageAccessRequired,
    is AppsUiState.Error,
    -> emptyList()
}
