package com.example.alldoccompose.ui.screens.states

import com.example.alldoccompose.domain.models.AppInfo

data class ProcessManagerUiState(
    val installedApps: List<AppInfo> = emptyList(),
    val systemApps: List<AppInfo> = emptyList(),
    val vitalApps: List<AppInfo> = emptyList(),
    val isLoading: Boolean = true,
) {
    /** Vital apps are listed but cannot be stopped, so they never take part in a selection. */
    val selectableApps: List<AppInfo>
        get() = installedApps + systemApps

    val isEmpty: Boolean
        get() = !isLoading &&
            installedApps.isEmpty() &&
            systemApps.isEmpty() &&
            vitalApps.isEmpty()
}
