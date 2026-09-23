package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models

import androidx.compose.runtime.Immutable
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity
import com.phone.cleaner.junk.remover.storage.boost.util.WhatsAppMediaType

@Immutable
data class WaMediaGroup(
    val type: WhatsAppMediaType,
    val items: List<WhatsAppMediaEntity>,
    val isLoading: Boolean,
) {
    val totalBytes: Long = items.sumOf { it.sizeInBytes }
    val sentBytes: Long = items.filter { it.isSent }.sumOf { it.sizeInBytes }
    val receivedBytes: Long = totalBytes - sentBytes
}
