package com.example.alldoccompose.domain.contact.usecase

import com.example.alldoccompose.domain.contact.model.ContactDeleteResult
import com.example.alldoccompose.domain.contact.repo.ContactsRepository

class DeleteContactsUseCase(
    private val contactsRepository: ContactsRepository,
) {
    suspend operator fun invoke(contactIds: Set<Long>): ContactDeleteResult {
        if (contactIds.isEmpty()) {
            return ContactDeleteResult(deletedCount = 0, failedCount = 0)
        }
        return contactsRepository.deleteContacts(contactIds)
    }
}
