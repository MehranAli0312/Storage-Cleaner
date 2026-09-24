package com.phone.cleaner.junk.remover.storage.boost.domain.contact.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactDeleteResult
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactFeatureFilter
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactFeatureProgress
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactHubCounts
import kotlinx.coroutines.flow.Flow

interface ContactsRepository {

    val dataVersion: Long

    suspend fun getContactHubCounts(forceRefresh: Boolean = false): ContactHubCounts

    fun queryFeatureFlow(
        filter: ContactFeatureFilter,
        forceRefresh: Boolean = false,
    ): Flow<ContactFeatureProgress>

    suspend fun deleteContacts(
        contactIds: Set<Long>,
        onProgress: (processed: Int) -> Unit,
    ): ContactDeleteResult

    suspend fun invalidateCache()
}
