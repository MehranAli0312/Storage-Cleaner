package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.data

import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity
import com.phone.cleaner.junk.remover.storage.boost.util.states.WhatsAppMediaLoadingState

internal fun WhatsAppMediaLoadingState.allItems(): List<WhatsAppMediaEntity> = when (this) {
    is WhatsAppMediaLoadingState.Success -> received + sent
    is WhatsAppMediaLoadingState.Complete -> received + sent
    else -> emptyList()
}

internal fun WhatsAppMediaLoadingState.isLoading(): Boolean =
    this is WhatsAppMediaLoadingState.Loading || this is WhatsAppMediaLoadingState.Idle
