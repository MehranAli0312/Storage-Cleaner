package com.phone.cleaner.junk.remover.storage.boost.domain.models

import androidx.annotation.Keep

@Keep
data class PhotoGroupSummary(
    val itemCount: Int,
    val totalSizeBytes: Long,
    val thumbnailPath: String?,
)
