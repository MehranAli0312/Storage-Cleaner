package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.data

import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AllDocumentEntity
import com.phone.cleaner.junk.remover.storage.boost.util.DocumentType
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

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
