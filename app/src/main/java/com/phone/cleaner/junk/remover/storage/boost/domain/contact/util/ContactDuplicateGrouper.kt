package com.phone.cleaner.junk.remover.storage.boost.domain.contact.util

import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactFeatureFilter
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactRecord
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.DuplicateContactGroup

object ContactDuplicateGrouper {

    fun group(
        contacts: List<ContactRecord>,
        filter: ContactFeatureFilter,
    ): List<DuplicateContactGroup> {
        val grouped = contacts
            .mapNotNull { contact ->
                duplicateGroupingKey(contact, filter)?.let { key -> key to contact }
            }
            .groupBy({ it.first }, { it.second })
            .filterValues { list -> list.size > 1 }

        return grouped.map { (key, list) ->
            DuplicateContactGroup(
                groupKey = key,
                displayLabel = duplicateGroupLabel(list, filter),
                contacts = list.sortedBy { it.displayName.lowercase() },
            )
        }.sortedBy { it.displayLabel.lowercase() }
    }

    fun duplicateGroupingKey(
        contact: ContactRecord,
        filter: ContactFeatureFilter,
    ): String? {
        return when (filter) {
            ContactFeatureFilter.DUPLICATE_BY_NAME ->
                normalizeName(contact.displayName).takeIf { it.isNotBlank() }

            ContactFeatureFilter.DUPLICATE_BY_NUMBER ->
                normalizePhone(contact.primaryPhone)

            ContactFeatureFilter.DUPLICATE_BY_EMAIL ->
                normalizeEmail(contact.primaryEmail)

            else -> null
        }
    }

    fun duplicateGroupLabel(
        contacts: List<ContactRecord>,
        filter: ContactFeatureFilter,
    ): String {
        val first = contacts.first()
        return when (filter) {
            ContactFeatureFilter.DUPLICATE_BY_NAME ->
                first.displayName.ifBlank { first.primaryPhone.orEmpty() }

            ContactFeatureFilter.DUPLICATE_BY_NUMBER -> first.primaryPhone.orEmpty()
            ContactFeatureFilter.DUPLICATE_BY_EMAIL -> first.primaryEmail.orEmpty()
            else -> first.displayName
        }
    }

    fun normalizeName(name: String): String =
        name.trim().lowercase().replace(Regex("\\s+"), " ")

    fun normalizePhone(phone: String?): String? {
        if (phone.isNullOrBlank()) return null
        val digits = phone.filter { it.isDigit() }
        return digits.ifBlank { null }
    }

    fun normalizeEmail(email: String?): String? =
        email?.trim()?.lowercase()?.takeIf { it.isNotBlank() }
}
