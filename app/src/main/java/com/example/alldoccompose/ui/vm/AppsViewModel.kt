package com.example.alldoccompose.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.domain.usecase.GetAppsUseCase
import com.example.alldoccompose.ui.screens.states.AppsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppsViewModel(
    private val getAppsUseCase: GetAppsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppsUiState())
    val uiState = _uiState.asStateFlow()

    fun loadUserInstalledApps() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val apps = getAppsUseCase.getUserInstalledApps()

            _uiState.update {
                it.copy(
                    installedApps = apps,
                    isLoading = false
                )
            }
        }
    }

    fun loadSystemApps() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val apps = getAppsUseCase.getSystemApps()

            _uiState.update {
                it.copy(
                    systemApps = apps,
                    isLoading = false
                )
            }
        }
    }
}
