package com.phone.cleaner.junk.remover.storage.boost.domain.contact.model

enum class ContactFeatureFilter {
    DUPLICATE_BY_NAME,
    DUPLICATE_BY_NUMBER,
    DUPLICATE_BY_EMAIL,
    INCOMPLETE_BY_NAME,
    INCOMPLETE_BY_NUMBER,
    WITHOUT_NAME,
    ALL_CONTACTS,
}

sealed interface ContactFeatureResult {
    data class DuplicateGroups(val groups: List<DuplicateContactGroup>) : ContactFeatureResult
    data class Contacts(val contacts: List<ContactRecord>) : ContactFeatureResult
}

val ContactFeatureFilter.isDuplicate: Boolean
    get() = when (this) {
        ContactFeatureFilter.DUPLICATE_BY_NAME,
        ContactFeatureFilter.DUPLICATE_BY_NUMBER,
        ContactFeatureFilter.DUPLICATE_BY_EMAIL,
        -> true

        ContactFeatureFilter.INCOMPLETE_BY_NAME,
        ContactFeatureFilter.INCOMPLETE_BY_NUMBER,
        ContactFeatureFilter.WITHOUT_NAME,
        ContactFeatureFilter.ALL_CONTACTS,
        -> false
    }
