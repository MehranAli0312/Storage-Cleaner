package com.example.alldoccompose.ui.screens.states

import androidx.annotation.StringRes
import com.example.alldoccompose.domain.models.SpeedTestPhase

data class InternetSpeedGoUiState(
    val isConnected: Boolean = false,
    val isCheckingConnection: Boolean = true,
)

data class InternetSpeedTestUiState(
    val phase: SpeedTestPhase = SpeedTestPhase.IDLE,
    val gaugeSpeedMbps: Float = 0f,
    val downloadMbps: Float? = null,
    val uploadMbps: Float? = null,
    val showTryAgain: Boolean = false,
    val isRunning: Boolean = false,
    @StringRes val statusMessageRes: Int? = null,
)

sealed interface InternetSpeedUiEvent {
    data object NavigateToTest : InternetSpeedUiEvent
    data class ShowToast(@StringRes val messageRes: Int) : InternetSpeedUiEvent
}
