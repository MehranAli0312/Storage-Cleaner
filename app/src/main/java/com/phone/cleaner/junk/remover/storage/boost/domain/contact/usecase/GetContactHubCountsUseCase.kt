package com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactHubCounts
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.repo.ContactBackupRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.repo.ContactsRepository

class GetContactHubCountsUseCase(
    private val contactsRepository: ContactsRepository,
    private val contactBackupRepository: ContactBackupRepository,
) {
    val dataVersion: Long
        get() = contactsRepository.dataVersion + contactBackupRepository.dataVersion

    suspend operator fun invoke(forceRefresh: Boolean = false): ContactHubCounts {
        val counts = contactsRepository.getContactHubCounts(forceRefresh)
        return counts.copy(backupContactsCount = contactBackupRepository.getBackupCount())
    }
}
