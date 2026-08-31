package com.phone.cleaner.junk.remover.storage.boost.domain.contact.util

import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactFeatureFilter
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactRecord
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.isDuplicate

object ContactFeatureRules {

    fun matchesFlatFilter(contact: ContactRecord, filter: ContactFeatureFilter): Boolean {
        if (filter.isDuplicate) return false
        return when (filter) {
            ContactFeatureFilter.INCOMPLETE_BY_NAME ->
                ContactIncompleteRules.hasIncompleteName(contact)

            ContactFeatureFilter.INCOMPLETE_BY_NUMBER ->
                ContactIncompleteRules.hasIncompleteNumber(contact)

            ContactFeatureFilter.WITHOUT_NAME ->
                ContactIncompleteRules.hasMissingName(contact)

            ContactFeatureFilter.ALL_CONTACTS -> true

            else -> false
        }
    }
}
