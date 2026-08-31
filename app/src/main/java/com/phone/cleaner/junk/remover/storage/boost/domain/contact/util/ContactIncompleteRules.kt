package com.phone.cleaner.junk.remover.storage.boost.domain.contact.util

import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactRecord

object ContactIncompleteRules {

    /**
     * Matches typical cleaner apps: no display name, or display is only a phone with no structured name.
     */
    fun hasMissingName(contact: ContactRecord): Boolean {
        val name = contact.displayName.trim()
        if (name.isEmpty()) return true
        if (contact.hasStructuredGivenOrFamily) return false
        return ContactDuplicateGrouper.normalizePhone(name) != null
    }

    fun hasIncompleteName(contact: ContactRecord): Boolean {
        val name = contact.displayName.trim()
        if (name.isEmpty()) return false
        val parts = name.split(Regex("\\s+")).filter { it.isNotBlank() }
        return parts.size < 2
    }

    fun hasIncompleteNumber(contact: ContactRecord): Boolean {
        return contact.primaryPhone.isNullOrBlank()
    }
}
