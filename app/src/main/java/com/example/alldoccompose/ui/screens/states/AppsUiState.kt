package com.example.alldoccompose.ui.screens.states

import com.example.alldoccompose.domain.models.PhoneApps

data class AppsUiState(
    val installedApps: List<PhoneApps> = emptyList(),
    val systemApps: List<PhoneApps> = emptyList(),
    val isLoading: Boolean = false
)
