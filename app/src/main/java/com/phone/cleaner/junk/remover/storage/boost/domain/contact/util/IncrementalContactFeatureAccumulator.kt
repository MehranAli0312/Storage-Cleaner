package com.phone.cleaner.junk.remover.storage.boost.domain.contact.util

import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactFeatureFilter
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactFeatureResult
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactRecord
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.DuplicateContactGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.isDuplicate

/**
 * Builds feature results incrementally as contacts arrive (streaming UI).
 *
 * Sort keys are computed once per contact and rows are placed with a binary search, so adding
 * a contact costs O(log n) comparisons instead of an O(n) scan with a fresh `lowercase()`
 * allocation per comparison. [snapshot] caches its result and only rebuilds when new contacts
 * arrived, which keeps progressive emissions cheap on large address books.
 */
class IncrementalContactFeatureAccumulator(
    private val filter: ContactFeatureFilter,
) {
    private class Keyed(val record: ContactRecord, val sortKey: String)

    private val flatMatches = mutableListOf<Keyed>()
    private val duplicateBuckets = linkedMapOf<String, MutableList<Keyed>>()

    private var dirty = true
    private var cachedSnapshot: ContactFeatureResult? = null

    fun add(contact: ContactRecord) {
        if (filter.isDuplicate) {
            val key = ContactDuplicateGrouper.duplicateGroupingKey(contact, filter) ?: return
            val bucket = duplicateBuckets.getOrPut(key) { mutableListOf() }
            insertSorted(bucket, contact)
            dirty = true
        } else if (ContactFeatureRules.matchesFlatFilter(contact, filter)) {
            insertSorted(flatMatches, contact)
            dirty = true
        }
    }

    fun addAll(contacts: List<ContactRecord>) {
        contacts.forEach(::add)
    }

    fun snapshot(): ContactFeatureResult {
        cachedSnapshot?.takeIf { !dirty }?.let { return it }

        val result = if (filter.isDuplicate) {
            ContactFeatureResult.DuplicateGroups(buildDuplicateGroups())
        } else {
            ContactFeatureResult.Contacts(flatMatches.map { it.record })
        }
        cachedSnapshot = result
        dirty = false
        return result
    }

    private fun buildDuplicateGroups(): List<DuplicateContactGroup> {
        val groups = ArrayList<DuplicateContactGroup>(duplicateBuckets.size)
        duplicateBuckets.forEach { (key, bucket) ->
            if (bucket.size <= 1) return@forEach
            val contacts = bucket.map { it.record }
            groups += DuplicateContactGroup(
                groupKey = key,
                displayLabel = ContactDuplicateGrouper.duplicateGroupLabel(contacts, filter),
                contacts = contacts,
            )
        }
        groups.sortBy { it.displayLabel.lowercase() }
        return groups
    }

    /** Keeps [list] ordered by display name without re-lowercasing on every comparison. */
    private fun insertSorted(list: MutableList<Keyed>, contact: ContactRecord) {
        val entry = Keyed(contact, contact.displayName.lowercase())
        var low = 0
        var high = list.size
        while (low < high) {
            val mid = (low + high) ushr 1
            if (list[mid].sortKey <= entry.sortKey) low = mid + 1 else high = mid
        }
        list.add(low, entry)
    }
}
