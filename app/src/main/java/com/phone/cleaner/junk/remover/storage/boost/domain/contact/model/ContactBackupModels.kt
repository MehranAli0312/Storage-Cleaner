package com.phone.cleaner.junk.remover.storage.boost.domain.contact.model

data class ContactBackupSummary(
    val id: String,
    val createdAtMillis: Long,
    val contactCount: Int,
)

data class BackedUpContact(
    val displayName: String,
    val phones: List<String>,
    val emails: List<String>,
)

data class ContactBackupDetail(
    val summary: ContactBackupSummary,
    val contacts: List<BackedUpContact>,
)

data class ContactBackupRestoreResult(
    val restoredCount: Int,
    val failedCount: Int,
)
