package com.phone.cleaner.junk.remover.storage.boost.domain.models

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class SortByAiCategory(
    val id: String,
    val title: String,
    val coverPath: String?,
    val files: List<MediaFile>,
) : Parcelable {
    val count: Int get() = files.size
    val totalSizeInBytes: Long get() = files.sumOf { it.sizeInBytes }
}
