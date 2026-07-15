package com.example.alldoccompose.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.usecase.CheckInternetConnectivityUseCase
import com.example.alldoccompose.ui.screens.states.InternetSpeedGoUiState
import com.example.alldoccompose.ui.screens.states.InternetSpeedUiEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class InternetSpeedGoViewModel(
    private val checkInternetConnectivityUseCase: CheckInternetConnectivityUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(InternetSpeedGoUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<InternetSpeedUiEvent>()
    val events = _events.asSharedFlow()

    init {
        refreshConnectivity()
    }

    fun refreshConnectivity() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingConnection = true) }
            val connected = checkInternetConnectivityUseCase()
            _uiState.update {
                it.copy(
                    isConnected = connected,
                    isCheckingConnection = false,
                )
            }
        }
    }

    fun onGoClicked() {
        viewModelScope.launch {
            val connected = checkInternetConnectivityUseCase()
            _uiState.update { it.copy(isConnected = connected) }
            if (connected) {
                _events.emit(InternetSpeedUiEvent.NavigateToTest)
            } else {
                _events.emit(InternetSpeedUiEvent.ShowToast(R.string.no_internet_connection))
            }
        }
    }
}
