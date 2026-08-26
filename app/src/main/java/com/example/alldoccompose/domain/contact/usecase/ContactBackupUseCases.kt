package com.example.alldoccompose.domain.contact.usecase

import com.example.alldoccompose.domain.contact.model.ContactBackupDetail
import com.example.alldoccompose.domain.contact.model.ContactBackupRestoreResult
import com.example.alldoccompose.domain.contact.model.ContactBackupSummary
import com.example.alldoccompose.domain.contact.repo.ContactBackupRepository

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
