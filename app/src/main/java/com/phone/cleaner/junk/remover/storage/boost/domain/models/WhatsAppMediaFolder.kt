package com.phone.cleaner.junk.remover.storage.boost.domain.models

import androidx.annotation.Keep

@Keep
data class WhatsAppMediaFolder(
    val path: String,
    val isSent: Boolean
)