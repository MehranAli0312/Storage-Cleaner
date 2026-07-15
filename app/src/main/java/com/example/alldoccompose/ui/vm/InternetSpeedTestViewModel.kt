package com.example.alldoccompose.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.SpeedTestPhase
import com.example.alldoccompose.domain.usecase.CheckInternetConnectivityUseCase
import com.example.alldoccompose.domain.usecase.RunSpeedTestUseCase
import com.example.alldoccompose.ui.screens.states.InternetSpeedTestUiState
import com.example.alldoccompose.ui.screens.states.InternetSpeedUiEvent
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

    init {
        startSpeedTest()
    }

    fun startSpeedTest() {
        if (speedTestJob?.isActive == true) return

        speedTestJob = viewModelScope.launch {
            val connected = checkInternetConnectivityUseCase()
            if (!connected) {
                _uiState.value = InternetSpeedTestUiState(
                    phase = SpeedTestPhase.ERROR,
                    statusMessageRes = R.string.no_internet_connection,
                )
                _events.emit(InternetSpeedUiEvent.ShowToast(R.string.no_internet_connection))
                return@launch
            }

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

    fun onTryAgainClicked() {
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
