package com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactBackupDetail
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactBackupRestoreResult
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactBackupSummary
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.repo.ContactBackupRepository

class ListContactBackupsUseCase(
    private val contactBackupRepository: ContactBackupRepository,
) {
    suspend operator fun invoke(): List<ContactBackupSummary> {
        return contactBackupRepository.listBackups()
    }
}

class GetContactBackupDetailUseCase(
    private val contactBackupRepository: ContactBackupRepository,
) {
    suspend operator fun invoke(backupId: String): ContactBackupDetail? {
        return contactBackupRepository.getBackupDetail(backupId)
    }
}

class CreateContactBackupUseCase(
    private val contactBackupRepository: ContactBackupRepository,
) {
    suspend operator fun invoke(): ContactBackupSummary {
        return contactBackupRepository.createBackup()
    }
}

class RestoreContactBackupUseCase(
    private val contactBackupRepository: ContactBackupRepository,
) {
    suspend operator fun invoke(backupId: String): ContactBackupRestoreResult {
        return contactBackupRepository.restoreBackup(backupId)
    }
}

class DeleteContactBackupUseCase(
    private val contactBackupRepository: ContactBackupRepository,
) {
    suspend operator fun invoke(backupId: String): Boolean {
        return contactBackupRepository.deleteBackup(backupId)
    }
}
