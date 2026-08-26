package com.example.alldoccompose.domain.contact.usecase

import com.example.alldoccompose.domain.contact.model.ContactFeatureFilter
import com.example.alldoccompose.domain.contact.model.ContactFeatureProgress
import com.example.alldoccompose.domain.contact.repo.ContactsRepository
import kotlinx.coroutines.flow.Flow

class GetContactFeatureUseCase(
    private val contactsRepository: ContactsRepository,
) {
    fun observe(
        filter: ContactFeatureFilter,
        forceRefresh: Boolean = false,
    ): Flow<ContactFeatureProgress> {
        return contactsRepository.queryFeatureFlow(filter, forceRefresh)
    }
}
