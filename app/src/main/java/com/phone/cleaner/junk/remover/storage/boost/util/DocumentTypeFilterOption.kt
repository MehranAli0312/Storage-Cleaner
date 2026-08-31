package com.phone.cleaner.junk.remover.storage.boost.util

enum class DocumentTypeFilterOption(val documentType: DocumentType? = null) {
    ALL(null),
    PDF(DocumentType.PDF),
    WORD(DocumentType.WORD),
    EXCEL(DocumentType.EXCEL),
    POWERPOINT(DocumentType.POWERPOINT),
    TEXT(DocumentType.TEXT),
    HTML(DocumentType.HTML),
}

fun <T> List<T>.filteredByDocumentType(
    option: DocumentTypeFilterOption,
    typeSelector: (T) -> DocumentType,
): List<T> {
    val type = option.documentType
    if (type == null) return this
    return filter { typeSelector(it) == type }
}
