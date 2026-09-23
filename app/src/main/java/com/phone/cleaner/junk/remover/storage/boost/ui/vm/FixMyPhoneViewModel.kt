package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneAction
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneMetric
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneProblem
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneSnapshot
import com.phone.cleaner.junk.remover.storage.boost.domain.models.checks
import com.phone.cleaner.junk.remover.storage.boost.domain.models.verifiableMetrics
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.DiagnoseFixMyPhoneUseCase
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.FixMyPhoneUiState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.FixMyPhoneVerification
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FixMyPhoneViewModel(
    private val diagnoseFixMyPhoneUseCase: DiagnoseFixMyPhoneUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<FixMyPhoneUiState>(FixMyPhoneUiState.SelectingProblem)
    val uiState = _uiState.asStateFlow()

    private var diagnoseJob: Job? = null

    private var baseline: FixMyPhoneSnapshot? = null

    private val pendingMetrics = mutableSetOf<FixMyPhoneMetric>()

    fun selectProblem(problem: FixMyPhoneProblem) {
        diagnoseJob?.cancel()
        pendingMetrics.clear()
        baseline = null

        diagnoseJob = viewModelScope.launch {
            _uiState.value = FixMyPhoneUiState.Diagnosing(problem = problem, checks = problem.checks)

            val diagnosis = diagnoseFixMyPhoneUseCase(problem) { check ->
                _uiState.update { state ->
                    if (state is FixMyPhoneUiState.Diagnosing && state.problem == problem) {
                        state.copy(completedChecks = state.completedChecks + check)
                    } else {
                        state
                    }
                }
            }
            baseline = diagnosis.snapshot
            _uiState.value = FixMyPhoneUiState.Ready(diagnosis)
        }
    }

    fun backToProblems() {
        diagnoseJob?.cancel()
        pendingMetrics.clear()
        baseline = null
        _uiState.value = FixMyPhoneUiState.SelectingProblem
    }

    fun onActionOpened(action: FixMyPhoneAction) {
        pendingMetrics += action.target.verifiableMetrics
    }

    fun verifyAfterReturn() {
        val metrics = pendingMetrics.toSet()
        if (metrics.isEmpty()) return

        val before = baseline ?: return
        val ready = _uiState.value as? FixMyPhoneUiState.Ready ?: return
        pendingMetrics.clear()

        viewModelScope.launch {
            _uiState.value = ready.copy(isVerifying = true, checkedAfterFix = true)

            val after = diagnoseFixMyPhoneUseCase.measure(metrics)

            val fresh = metrics
                .sortedBy { it.ordinal }
                .mapNotNull { metric ->
                    val beforeValue = before.valueOf(metric) ?: return@mapNotNull null
                    val afterValue = after.valueOf(metric) ?: return@mapNotNull null
                    FixMyPhoneVerification(metric, beforeValue, afterValue)
                }

            val merged = (fresh + ready.verifications).distinctBy { it.metric }

            val current = _uiState.value as? FixMyPhoneUiState.Ready ?: ready
            _uiState.value = current.copy(
                verifications = merged.sortedBy { it.metric.ordinal },
                isVerifying = false,
                checkedAfterFix = true,
            )
        }
    }
}
