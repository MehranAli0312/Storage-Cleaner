package com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactFeatureFilter
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactFeatureProgress
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.repo.ContactsRepository
import kotlinx.coroutines.flow.Flow

class GetContactFeatureUseCase(
    private val contactsRepository: ContactsRepository,
) {
    val dataVersion: Long get() = contactsRepository.dataVersion

    fun observe(
        filter: ContactFeatureFilter,
        forceRefresh: Boolean = false,
    ): Flow<ContactFeatureProgress> {
        return contactsRepository.queryFeatureFlow(filter, forceRefresh)
    }
}
