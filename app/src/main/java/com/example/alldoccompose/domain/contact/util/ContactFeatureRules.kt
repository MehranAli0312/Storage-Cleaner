package com.example.alldoccompose.domain.contact.util

import com.example.alldoccompose.domain.contact.model.ContactFeatureFilter
import com.example.alldoccompose.domain.contact.model.ContactRecord
import com.example.alldoccompose.domain.contact.model.isDuplicate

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
