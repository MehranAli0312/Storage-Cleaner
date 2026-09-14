package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.SpeedTestPhase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.CheckInternetConnectivityUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.RunSpeedTestUseCase
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.InternetSpeedTestUiState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.InternetSpeedUiEvent
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class InternetSpeedTestViewModel(
    private val checkInternetConnectivityUseCase: CheckInternetConnectivityUseCase,
    private val runSpeedTestUseCase: RunSpeedTestUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(InternetSpeedTestUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<InternetSpeedUiEvent>()
    val events = _events.asSharedFlow()

    private var speedTestJob: Job? = null
    private var hasStartedTest = false
    private var hasHandledInitialConnection = false

    init {
        observeConnectivity()
    }

    private fun observeConnectivity() {
        viewModelScope.launch {
            checkInternetConnectivityUseCase.observe().collect { connected ->
                _uiState.update { it.copy(isCheckingConnection = false) }

                if (!hasHandledInitialConnection) {
                    hasHandledInitialConnection = true
                    if (connected) {
                        startSpeedTest()
                    } else {
                        _uiState.update { it.copy(showNoInternetSheet = true) }
                    }
                    return@collect
                }

                if (connected && _uiState.value.showNoInternetSheet) {
                    _uiState.update { it.copy(showNoInternetSheet = false) }
                    startSpeedTest()
                }
            }
        }
    }

    fun startSpeedTest() {
        if (speedTestJob?.isActive == true) return

        speedTestJob = viewModelScope.launch {
            val connected = checkInternetConnectivityUseCase()
            if (!connected) {
                _uiState.update {
                    it.copy(
                        showNoInternetSheet = true,
                        phase = SpeedTestPhase.IDLE,
                        isRunning = false,
                        showTryAgain = false,
                        isCheckingConnection = false,
                        statusMessageRes = null,
                    )
                }
                return@launch
            }

            hasStartedTest = true
            _uiState.value = InternetSpeedTestUiState(
                phase = SpeedTestPhase.CONNECTING,
                isRunning = true,
                showTryAgain = false,
                statusMessageRes = R.string.speed_test_connecting,
            )

            try {
                runSpeedTestUseCase { progress ->
                    _uiState.update { current ->
                        current.copy(
                            phase = progress.phase,
                            gaugeSpeedMbps = progress.currentSpeedMbps,
                            downloadMbps = progress.downloadMbps,
                            uploadMbps = progress.uploadMbps,
                            isRunning = progress.phase != SpeedTestPhase.COMPLETED,
                            showTryAgain = progress.phase == SpeedTestPhase.COMPLETED,
                            statusMessageRes = progress.phase.toStatusMessageRes(),
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        phase = SpeedTestPhase.ERROR,
                        isRunning = false,
                        showTryAgain = true,
                        statusMessageRes = R.string.speed_test_failed,
                    )
                }
                _events.emit(InternetSpeedUiEvent.ShowToast(R.string.speed_test_failed))
            }
        }
    }

    fun dismissNoInternetSheet() {
        _uiState.update { it.copy(showNoInternetSheet = false) }
    }

    fun onTryAgainClicked() {
        if (_uiState.value.isRunning) return
        hasStartedTest = false
        _uiState.value = InternetSpeedTestUiState(
            phase = SpeedTestPhase.IDLE,
            isRunning = true,
            showTryAgain = false,
            statusMessageRes = R.string.speed_test_connecting,
        )
        speedTestJob?.cancel()
        speedTestJob = null
        startSpeedTest()
    }

    override fun onCleared() {
        speedTestJob?.cancel()
        super.onCleared()
    }

    private fun SpeedTestPhase.toStatusMessageRes(): Int = when (this) {
        SpeedTestPhase.IDLE -> R.string.speed_test_preparing
        SpeedTestPhase.CONNECTING -> R.string.speed_test_connecting
        SpeedTestPhase.TESTING_DOWNLOAD -> R.string.speed_test_testing_download
        SpeedTestPhase.TESTING_UPLOAD -> R.string.speed_test_testing_upload
        SpeedTestPhase.COMPLETED -> R.string.speed_test_completed
        SpeedTestPhase.ERROR -> R.string.speed_test_failed
    }
}
