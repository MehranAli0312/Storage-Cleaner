package com.example.alldoccompose.domain.contact.util

import com.example.alldoccompose.domain.contact.model.ContactFeatureFilter
import com.example.alldoccompose.domain.contact.model.ContactFeatureResult
import com.example.alldoccompose.domain.contact.model.ContactRecord
import com.example.alldoccompose.domain.contact.model.DuplicateContactGroup
import com.example.alldoccompose.domain.contact.model.isDuplicate

/**
 * Builds feature results incrementally as contacts arrive (streaming UI).
 */
class IncrementalContactFeatureAccumulator(
    private val filter: ContactFeatureFilter,
) {
    private val flatMatches = mutableListOf<ContactRecord>()
    private val duplicateBuckets = linkedMapOf<String, MutableList<ContactRecord>>()

    fun add(contact: ContactRecord) {
        if (filter.isDuplicate) {
            ContactDuplicateGrouper.duplicateGroupingKey(contact, filter)?.let { key ->
                duplicateBuckets.getOrPut(key) { mutableListOf() }.add(contact)
            }
        } else if (ContactFeatureRules.matchesFlatFilter(contact, filter)) {
            insertSortedByName(flatMatches, contact)
        }
    }

    fun snapshot(): ContactFeatureResult {
        return if (filter.isDuplicate) {
            ContactFeatureResult.DuplicateGroups(buildDuplicateGroups())
        } else {
            ContactFeatureResult.Contacts(flatMatches.toList())
        }
    }

    private fun buildDuplicateGroups(): List<DuplicateContactGroup> {
        return duplicateBuckets
            .filterValues { contacts -> contacts.size > 1 }
            .map { (key, contacts) ->
                DuplicateContactGroup(
                    groupKey = key,
                    displayLabel = ContactDuplicateGrouper.duplicateGroupLabel(contacts, filter),
                    contacts = contacts.sortedBy { it.displayName.lowercase() },
                )
            }
            .sortedBy { it.displayLabel.lowercase() }
    }

    private fun insertSortedByName(list: MutableList<ContactRecord>, contact: ContactRecord) {
        val key = contact.displayName.lowercase()
        var index = 0
        while (index < list.size && list[index].displayName.lowercase() <= key) {
            index++
        }
        list.add(index, contact)
    }
}
