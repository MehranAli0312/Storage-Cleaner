package com.phone.cleaner.junk.remover.storage.boost.domain.contact.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.BackedUpContact
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactBackupDetail
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactBackupRestoreResult
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactBackupSummary

interface ContactBackupRepository {
    suspend fun listBackups(): List<ContactBackupSummary>
    suspend fun getBackupCount(): Int
    suspend fun getBackupDetail(backupId: String): ContactBackupDetail?
    suspend fun createBackup(): ContactBackupSummary
    suspend fun restoreBackup(backupId: String): ContactBackupRestoreResult

    /** Returns false when the backup no longer exists. */
    suspend fun deleteBackup(backupId: String): Boolean
}
