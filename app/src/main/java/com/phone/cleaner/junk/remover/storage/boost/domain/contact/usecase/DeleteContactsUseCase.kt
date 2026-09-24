package com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactDeleteResult
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.repo.ContactsRepository

class DeleteContactsUseCase(
    private val contactsRepository: ContactsRepository,
) {
    suspend operator fun invoke(
        contactIds: Set<Long>,
        onProgress: (processed: Int) -> Unit = {},
    ): ContactDeleteResult {
        if (contactIds.isEmpty()) {
            return ContactDeleteResult(deletedIds = emptySet(), failedCount = 0)
        }
        return contactsRepository.deleteContacts(contactIds, onProgress)
    }
}
