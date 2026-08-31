package com.phone.cleaner.junk.remover.storage.boost.domain.contact.model

data class DuplicateContactGroup(
    val groupKey: String,
    val displayLabel: String,
    val contacts: List<ContactRecord>,
) {
    val count: Int get() = contacts.size
}
