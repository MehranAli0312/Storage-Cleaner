package com.phone.cleaner.junk.remover.storage.boost.util.states

import androidx.annotation.Keep
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity

sealed class WhatsAppMediaLoadingState {

    @Keep
    data object Idle : WhatsAppMediaLoadingState()

    @Keep
    data object Loading : WhatsAppMediaLoadingState()

    @Keep
    data class Success(
        val received: List<WhatsAppMediaEntity> = emptyList(),
        val sent: List<WhatsAppMediaEntity> = emptyList()
    ) : WhatsAppMediaLoadingState()

    @Keep
    data class Complete(
        val received: List<WhatsAppMediaEntity> = emptyList(),
        val sent: List<WhatsAppMediaEntity> = emptyList(),
        val isReceivedEmpty: Boolean = received.isEmpty(),
        val isSentEmpty: Boolean = sent.isEmpty()
    ) : WhatsAppMediaLoadingState()

    @Keep
    data class Error(val message: String) : WhatsAppMediaLoadingState()
}
