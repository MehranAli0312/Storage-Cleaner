package com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models

import com.phone.cleaner.junk.remover.storage.boost.util.DocumentType

enum class FileManagerSection(val documentType: DocumentType?) {
    ALL(null),
    OLD(null),
    PDF(DocumentType.PDF),
    WORD(DocumentType.WORD),
    EXCEL(DocumentType.EXCEL),
    POWERPOINT(DocumentType.POWERPOINT),
    TEXT(DocumentType.TEXT),
    HTML(DocumentType.HTML),
    ;

    companion object {
        fun of(type: DocumentType): FileManagerSection = entries.first { it.documentType == type }
    }
}
