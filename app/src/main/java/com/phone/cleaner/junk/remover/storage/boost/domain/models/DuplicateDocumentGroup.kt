package com.phone.cleaner.junk.remover.storage.boost.domain.models

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class DuplicateDocumentGroup(
    val files: List<AllDocumentEntity>,
) : Parcelable {

    val count: Int get() = files.size

    val totalSizeInBytes: Long get() = files.sumOf { it.sizeInBytes }
}
