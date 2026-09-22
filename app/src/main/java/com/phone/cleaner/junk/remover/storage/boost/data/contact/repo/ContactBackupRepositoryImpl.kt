package com.phone.cleaner.junk.remover.storage.boost.data.contact.repo

import com.phone.cleaner.junk.remover.storage.boost.data.contact.local.ContactBackupFileStore
import com.phone.cleaner.junk.remover.storage.boost.data.contact.local.ContactBackupRestoreDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.contact.local.ContactsLocalDataSource
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactBackupDetail
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactBackupRestoreResult
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactBackupSummary
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.repo.ContactBackupRepository
import java.util.concurrent.atomic.AtomicLong

class ContactBackupRepositoryImpl(
    private val contactsLocalDataSource: ContactsLocalDataSource,
    private val backupFileStore: ContactBackupFileStore,
    private val backupRestoreDataSource: ContactBackupRestoreDataSource,
) : ContactBackupRepository {

    private val version = AtomicLong(0L)

    override val dataVersion: Long get() = version.get()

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
        return backupFileStore.writeBackup(contacts).also { version.incrementAndGet() }
    }

    override suspend fun deleteBackup(backupId: String): Boolean {
        val deleted = backupFileStore.deleteBackup(backupId)
        if (deleted) version.incrementAndGet()
        return deleted
    }

    override suspend fun restoreBackup(backupId: String): ContactBackupRestoreResult {
        val detail = backupFileStore.readDetail(backupId)
            ?: return ContactBackupRestoreResult(restoredCount = 0, failedCount = 0)
        return backupRestoreDataSource.restoreContacts(detail.contacts)
    }
}
