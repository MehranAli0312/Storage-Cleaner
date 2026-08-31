package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneAction
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneMetric
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneProblem
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneSnapshot
import com.phone.cleaner.junk.remover.storage.boost.domain.models.verifiableMetrics
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.DiagnoseFixMyPhoneUseCase
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.FixMyPhoneUiState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.FixMyPhoneVerification
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Holds one diagnosis for as long as the user is working through it.
 *
 * The plan sends the user out into other screens and system settings, and the readings taken
 * at diagnosis time are the only "before" there will ever be — so they are kept here, in a
 * ViewModel that outlives every one of those trips because the Fix My Phone entry stays on
 * the back stack behind them.
 */
class FixMyPhoneViewModel(
    private val diagnoseFixMyPhoneUseCase: DiagnoseFixMyPhoneUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<FixMyPhoneUiState>(FixMyPhoneUiState.SelectingProblem)
    val uiState = _uiState.asStateFlow()

    private var diagnoseJob: Job? = null

    /** The readings behind the current diagnosis — the "before" every check compares against. */
    private var baseline: FixMyPhoneSnapshot? = null

    /** What the steps opened so far could have moved, collected until the user comes back. */
    private val pendingMetrics = mutableSetOf<FixMyPhoneMetric>()

    fun selectProblem(problem: FixMyPhoneProblem) {
        diagnoseJob?.cancel()
        pendingMetrics.clear()
        baseline = null

        diagnoseJob = viewModelScope.launch {
            _uiState.value = FixMyPhoneUiState.Diagnosing(problem)

            val diagnosis = diagnoseFixMyPhoneUseCase(problem)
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

    /**
     * Records what an opened step could change.
     *
     * Called only once the action has actually been launched, so a step the permission gate
     * turned back never leaves something to verify behind it.
     */
    fun onActionOpened(action: FixMyPhoneAction) {
        pendingMetrics += action.target.verifiableMetrics
    }

    /**
     * Re-reads the metrics the opened steps could have moved, now that the user is back.
     *
     * Nothing pending means nothing to check — either the screen has only just opened, or the
     * last step was one whose effect this app cannot measure — and in both cases the quiet
     * answer is to say nothing rather than to re-read and imply a result.
     */
    fun verifyAfterReturn() {
        val metrics = pendingMetrics.toSet()
        if (metrics.isEmpty()) return

        val before = baseline ?: return
        val ready = _uiState.value as? FixMyPhoneUiState.Ready ?: return
        pendingMetrics.clear()

        viewModelScope.launch {
            _uiState.value = ready.copy(isVerifying = true, checkedAfterFix = true)

            val after = diagnoseFixMyPhoneUseCase.measure(metrics)

            // A metric only survives if both readings exist: half a comparison proves nothing.
            val fresh = metrics
                .sortedBy { it.ordinal }
                .mapNotNull { metric ->
                    val beforeValue = before.valueOf(metric) ?: return@mapNotNull null
                    val afterValue = after.valueOf(metric) ?: return@mapNotNull null
                    FixMyPhoneVerification(metric, beforeValue, afterValue)
                }

            // The baseline deliberately stays at diagnosis time, so a second fix on the same
            // metric reads as the total change since the problem was reported.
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
