package com.phone.cleaner.junk.remover.storage.boost.domain.contact.model

data class ContactRecord(
    val id: Long,
    val lookupKey: String,
    val displayName: String,
    val primaryPhone: String?,
    val primaryEmail: String?,
    val photoUri: String?,
    val hasStructuredGivenOrFamily: Boolean = false,
) {
    val selectionKey: String get() = id.toString()
}
