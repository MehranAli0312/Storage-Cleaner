package com.example.alldoccompose.ui.screens.duplicate.data

import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.AllDocumentEntity
import com.example.alldoccompose.util.DocumentType
import com.example.alldoccompose.util.formatStorageSize

internal fun buildFileMeta(file: AllDocumentEntity): String {
    val date = file.readableDate.substringBefore(' ').ifBlank { file.readableDate }
    return "${file.sizeInBytes.formatStorageSize()} • $date"
}

internal fun documentTypeIconRes(type: DocumentType, extension: String): Int = when (type) {
    DocumentType.PDF -> R.drawable.ic_pdf
    DocumentType.POWERPOINT -> R.drawable.ic_ppt
    DocumentType.EXCEL -> R.drawable.ic_xl
    DocumentType.WORD -> R.drawable.ic_doc
    DocumentType.TEXT -> R.drawable.ic_text
    DocumentType.HTML -> R.drawable.ic_files_sample
}
