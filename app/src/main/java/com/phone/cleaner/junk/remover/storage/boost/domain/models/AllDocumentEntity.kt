package com.phone.cleaner.junk.remover.storage.boost.domain.models

import android.os.Parcelable
import androidx.annotation.Keep
import com.phone.cleaner.junk.remover.storage.boost.util.DocumentType
import com.phone.cleaner.junk.remover.storage.boost.util.toReadableDate
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class AllDocumentEntity(
    val path: String,
    val name: String,
    val sizeInBytes: Long,
    val dateModifiedRaw: Long,
    val documentType: DocumentType,
    val fileExtension: String
) : Parcelable {

    val readableDate: String get() = dateModifiedRaw.toReadableDate()
}
