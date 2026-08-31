package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatteryOptimizeStep
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetBatteryInfoUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.OptimizeBatteryStepsUseCase
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryOptimizeStepStatus
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryOptimizeStepUi
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUiState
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

    fun toggleStep(step: BatteryOptimizeStep) {
        if (_uiState.value.isOptimizationRunning || _uiState.value.isOptimizationComplete) return
        _uiState.update { state ->
            val next = state.selectedSteps.toMutableSet()
            if (step in next) next.remove(step) else next.add(step)
            state.copy(selectedSteps = next)
        }
    }

    fun selectAllSteps() {
        if (_uiState.value.isOptimizationRunning || _uiState.value.isOptimizationComplete) return
        _uiState.update { it.copy(selectedSteps = BatteryOptimizeStep.ordered.toSet()) }
    }

    fun clearStepSelection() {
        if (_uiState.value.isOptimizationRunning || _uiState.value.isOptimizationComplete) return
        _uiState.update { it.copy(selectedSteps = emptySet()) }
    }

    fun prepareForOptimization() {
        if (!_uiState.value.hasSelectedSteps) return
        hasStartedOptimization = false
        _uiState.update { state ->
            state.copy(
                isOptimizationRunning = false,
                isOptimizationComplete = false,
                optimizeSteps = BatteryOptimizeStep.ordered.map { step ->
                    BatteryOptimizeStepUi(step = step)
                },
            )
        }
    }

    /** Call once when BatteryInfoScreen is shown. */
    fun startOptimizationIfNeeded() {
        if (hasStartedOptimization) return

        val selected = _uiState.value.selectedSteps
        if (selected.isEmpty()) return

        hasStartedOptimization = true

        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isOptimizationRunning = true,
                    isOptimizationComplete = false,
                    optimizeSteps = BatteryOptimizeStep.ordered.map { step ->
                        BatteryOptimizeStepUi(
                            step = step,
                            status = if (step in selected) {
                                BatteryOptimizeStepStatus.HIDDEN
                            } else {
                                BatteryOptimizeStepStatus.HIDDEN
                            },
                        )
                    },
                )
            }

            optimizeBatteryStepsUseCase(
                steps = selected,
                onStepStarted = ::markStepRunning,
                onStepCompleted = ::markStepFinished,
                onAllCompleted = {
                    _uiState.update {
                        it.copy(
                            isOptimizationComplete = true,
                            isOptimizationRunning = false,
                        )
                    }
                },
            )
        }
    }

    private fun markStepRunning(step: BatteryOptimizeStep) {
        updateStep(step, BatteryOptimizeStepStatus.RUNNING)
    }

    private fun markStepFinished(step: BatteryOptimizeStep, applied: Boolean) {
        updateStep(
            step,
            if (applied) BatteryOptimizeStepStatus.COMPLETED else BatteryOptimizeStepStatus.SKIPPED,
        )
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
                        selectedSteps = current.selectedSteps,
                        optimizeSteps = current.optimizeSteps,
                        isOptimizationRunning = current.isOptimizationRunning,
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
