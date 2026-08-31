package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo

data class AppsUiState(
    val installedApps: List<AppInfo> = emptyList(),
    val systemApps: List<AppInfo> = emptyList(),
    val isLoading: Boolean = false
)
