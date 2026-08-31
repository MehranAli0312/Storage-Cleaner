package com.phone.cleaner.junk.remover.storage.boost.domain.contact.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactDeleteResult
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactFeatureFilter
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactFeatureProgress
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactHubCounts
import kotlinx.coroutines.flow.Flow

interface ContactsRepository {

    /**
     * Contacts are read once and reused across the contact features; pass [forceRefresh] to
     * re-read the provider (pull to refresh, permission just granted, after an external edit).
     */
    suspend fun getContactHubCounts(forceRefresh: Boolean = false): ContactHubCounts

    fun queryFeatureFlow(
        filter: ContactFeatureFilter,
        forceRefresh: Boolean = false,
    ): Flow<ContactFeatureProgress>

    suspend fun deleteContacts(contactIds: Set<Long>): ContactDeleteResult

    /** Drops the shared contact snapshot so the next read hits the provider again. */
    suspend fun invalidateCache()
}
