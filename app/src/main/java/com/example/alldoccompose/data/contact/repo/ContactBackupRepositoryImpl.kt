package com.example.alldoccompose.data.contact.repo

import com.example.alldoccompose.data.contact.local.ContactBackupFileStore
import com.example.alldoccompose.data.contact.local.ContactBackupRestoreDataSource
import com.example.alldoccompose.data.contact.local.ContactsLocalDataSource
import com.example.alldoccompose.domain.contact.model.ContactBackupDetail
import com.example.alldoccompose.domain.contact.model.ContactBackupRestoreResult
import com.example.alldoccompose.domain.contact.model.ContactBackupSummary
import com.example.alldoccompose.domain.contact.repo.ContactBackupRepository

class ContactBackupRepositoryImpl(
    private val contactsLocalDataSource: ContactsLocalDataSource,
    private val backupFileStore: ContactBackupFileStore,
    private val backupRestoreDataSource: ContactBackupRestoreDataSource,
) : ContactBackupRepository {

    override suspend fun listBackups(): List<ContactBackupSummary> {
        return backupFileStore.listSummaries()
    }

    override suspend fun getBackupCount(): Int {
        return backupFileStore.getBackupCount()
    }

    override suspend fun getBackupDetail(backupId: String): ContactBackupDetail? {
        return backupFileStore.readDetail(backupId)
    }

    override suspend fun createBackup(): ContactBackupSummary {
        val contacts = contactsLocalDataSource.exportContactsForBackup()
        return backupFileStore.writeBackup(contacts)
    }

    override suspend fun deleteBackup(backupId: String): Boolean {
        return backupFileStore.deleteBackup(backupId)
    }

    override suspend fun restoreBackup(backupId: String): ContactBackupRestoreResult {
        val detail = backupFileStore.readDetail(backupId)
            ?: return ContactBackupRestoreResult(restoredCount = 0, failedCount = 0)
        return backupRestoreDataSource.restoreContacts(detail.contacts)
    }
}
