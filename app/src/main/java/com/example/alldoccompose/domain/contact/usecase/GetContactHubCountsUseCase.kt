package com.example.alldoccompose.domain.contact.usecase

import com.example.alldoccompose.domain.contact.model.ContactHubCounts
import com.example.alldoccompose.domain.contact.repo.ContactBackupRepository
import com.example.alldoccompose.domain.contact.repo.ContactsRepository

class GetContactHubCountsUseCase(
    private val contactsRepository: ContactsRepository,
    private val contactBackupRepository: ContactBackupRepository,
) {
    suspend operator fun invoke(forceRefresh: Boolean = false): ContactHubCounts {
        val counts = contactsRepository.getContactHubCounts(forceRefresh)
        return counts.copy(backupContactsCount = contactBackupRepository.getBackupCount())
    }
}
