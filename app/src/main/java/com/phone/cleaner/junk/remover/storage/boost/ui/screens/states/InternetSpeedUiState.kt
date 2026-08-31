package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.domain.models.SpeedTestPhase

data class InternetSpeedTestUiState(
    val phase: SpeedTestPhase = SpeedTestPhase.IDLE,
    val gaugeSpeedMbps: Float = 0f,
    val downloadMbps: Float? = null,
    val uploadMbps: Float? = null,
    val showTryAgain: Boolean = false,
    val isRunning: Boolean = false,
    val showNoInternetSheet: Boolean = false,
    val isCheckingConnection: Boolean = true,
    @StringRes val statusMessageRes: Int? = null,
)

sealed interface InternetSpeedUiEvent {
    data class ShowToast(@StringRes val messageRes: Int) : InternetSpeedUiEvent
}
