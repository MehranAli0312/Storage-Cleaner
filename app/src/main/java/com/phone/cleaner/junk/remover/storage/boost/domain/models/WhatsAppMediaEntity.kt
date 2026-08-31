package com.phone.cleaner.junk.remover.storage.boost.domain.models

import androidx.annotation.Keep
import com.phone.cleaner.junk.remover.storage.boost.util.WhatsAppMediaType

@Keep
data class WhatsAppMediaEntity(
    val path: String,
    val name: String,
    val readableSize: String,
    val readableDate: String,
    val sizeInBytes: Long,
    val dateModified: Long,
    val mediaType: WhatsAppMediaType,
    val isSent: Boolean = false,
    val thumbnailPath: String? = null,
    val duration: Long? = null
)
