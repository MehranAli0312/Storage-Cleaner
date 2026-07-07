package com.example.alldoccompose.domain.models

import android.os.Parcelable
import androidx.annotation.Keep
import com.example.alldoccompose.util.DocumentType
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class AllDocumentEntity(
    val path: String,
    val name: String,
    val readableSize: String,
    val readableDate: String,
    val sizeInBytes: Long,
    val dateModifiedRaw: Long,
    val documentType: DocumentType,
    val fileExtension: String
) : Parcelable {
}