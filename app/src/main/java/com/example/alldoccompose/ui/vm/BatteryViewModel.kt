package com.example.alldoccompose.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.domain.usecase.GetBatteryInfoUseCase
import com.example.alldoccompose.ui.screens.states.BatteryUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

class BatteryViewModel(
    private val getBatteryInfoUseCase: GetBatteryInfoUseCase
) : ViewModel() {
    private val _uiState =
        MutableStateFlow(
            BatteryUiState()
        )

    val uiState =
        _uiState.asStateFlow()

    init {
        observeBattery()
        loadBatteryCapacity()
    }

    private fun observeBattery() {

        getBatteryInfoUseCase()
            .onEach { battery ->
                _uiState.update {
                    battery.copy(
                        capacity =
                            _uiState.value.capacity
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun loadBatteryCapacity() {

        val capacity =
            getBatteryInfoUseCase
                .getBatteryCapacity()

        _uiState.update {
            it.copy(
                capacity = capacity
            )
        }
    }
}
