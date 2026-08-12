package com.example.alldoccompose.ui.screens.filecleaner.data

import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.AllDocumentEntity
import com.example.alldoccompose.util.DocumentType
import com.example.alldoccompose.util.states.AllDocumentsExtractionState

internal fun documentTypeIconRes(type: DocumentType, extension: String): Int = when (type) {
    DocumentType.PDF -> R.drawable.ic_pdf
    DocumentType.POWERPOINT -> R.drawable.ic_ppt
    DocumentType.EXCEL -> R.drawable.ic_xl
    DocumentType.WORD -> R.drawable.ic_doc
    DocumentType.TEXT -> R.drawable.ic_text
    DocumentType.HTML -> R.drawable.ic_files_sample
}

internal fun AllDocumentsExtractionState.documentItems(): List<AllDocumentEntity> = when (this) {
    is AllDocumentsExtractionState.Success -> documents
    is AllDocumentsExtractionState.Complete -> documents
    else -> emptyList()
}
