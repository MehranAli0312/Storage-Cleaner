package com.phone.cleaner.junk.remover.storage.boost.domain.models

import android.os.Parcelable
import androidx.annotation.Keep
import com.phone.cleaner.junk.remover.storage.boost.util.toReadableDate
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
    val sizeInBytes: Long,
    val dateModified: Long,
    val mediaType: MediaType = MediaType.IMAGE,
    val durationMs: Long = 0L,
) : Parcelable {

    val readableDate: String get() = dateModified.toReadableDate()
}
