package com.example.alldoccompose.ui.screens.states

import com.example.alldoccompose.domain.models.AppInfo

data class AppsUiState(
    val installedApps: List<AppInfo> = emptyList(),
    val systemApps: List<AppInfo> = emptyList(),
    val isLoading: Boolean = false
)
