package com.example.alldoccompose.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.domain.models.BatteryOptimizeStep
import com.example.alldoccompose.domain.usecase.GetBatteryInfoUseCase
import com.example.alldoccompose.domain.usecase.OptimizeBatteryStepsUseCase
import com.example.alldoccompose.ui.screens.states.BatteryOptimizeStepStatus
import com.example.alldoccompose.ui.screens.states.BatteryOptimizeStepUi
import com.example.alldoccompose.ui.screens.states.BatteryUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BatteryViewModel(
    private val getBatteryInfoUseCase: GetBatteryInfoUseCase,
    private val optimizeBatteryStepsUseCase: OptimizeBatteryStepsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BatteryUiState())
    val uiState = _uiState.asStateFlow()

    private var hasStartedOptimization = false

    init {
        loadBatteryCapacity()
        observeBattery()
    }

    /** Call once when BatteryInfoScreen is shown (Continue from manager). */
    fun startOptimizationIfNeeded() {
        if (hasStartedOptimization) return
        hasStartedOptimization = true

        viewModelScope.launch {
            optimizeBatteryStepsUseCase(
                onStepStarted = ::markStepRunning,
                onStepCompleted = ::markStepCompleted,
                onAllCompleted = {
                    _uiState.update { it.copy(isOptimizationComplete = true) }
                },
            )
        }
    }

    private fun markStepRunning(step: BatteryOptimizeStep) {
        updateStep(step, BatteryOptimizeStepStatus.RUNNING)
    }

    private fun markStepCompleted(step: BatteryOptimizeStep) {
        updateStep(step, BatteryOptimizeStepStatus.COMPLETED)
    }

    private fun updateStep(step: BatteryOptimizeStep, status: BatteryOptimizeStepStatus) {
        _uiState.update { state ->
            state.copy(
                optimizeSteps = state.optimizeSteps.map { item ->
                    if (item.step == step) BatteryOptimizeStepUi(step = step, status = status)
                    else item
                },
            )
        }
    }

    private fun observeBattery() {
        getBatteryInfoUseCase()
            .onEach { battery ->
                _uiState.update { current ->
                    battery.copy(
                        capacity = current.capacity,
                        optimizeSteps = current.optimizeSteps,
                        isOptimizationComplete = current.isOptimizationComplete,
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun loadBatteryCapacity() {
        val capacity = getBatteryInfoUseCase.getBatteryCapacity()
        _uiState.update { it.copy(capacity = capacity) }
    }
}
