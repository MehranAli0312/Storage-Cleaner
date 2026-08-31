package com.phone.cleaner.junk.remover.storage.boost.domain.models

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

enum class MediaType {
    IMAGE,
    VIDEO
}

@Keep
@Parcelize
data class MediaFile(
    val path: String,
    val name: String,
    val readableSize: String,
    val readableDate: String,
    val sizeInBytes: Long,
    val dateModified: Long,
    val mediaType: MediaType= MediaType.IMAGE,
) : Parcelable
