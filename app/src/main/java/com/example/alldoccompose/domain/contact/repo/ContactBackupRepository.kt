package com.example.alldoccompose.domain.contact.repo

import com.example.alldoccompose.domain.contact.model.BackedUpContact
import com.example.alldoccompose.domain.contact.model.ContactBackupDetail
import com.example.alldoccompose.domain.contact.model.ContactBackupRestoreResult
import com.example.alldoccompose.domain.contact.model.ContactBackupSummary

interface ContactBackupRepository {
    suspend fun listBackups(): List<ContactBackupSummary>
    suspend fun getBackupCount(): Int
    suspend fun getBackupDetail(backupId: String): ContactBackupDetail?
    suspend fun createBackup(): ContactBackupSummary
    suspend fun restoreBackup(backupId: String): ContactBackupRestoreResult

    /** Returns false when the backup no longer exists. */
    suspend fun deleteBackup(backupId: String): Boolean
}
