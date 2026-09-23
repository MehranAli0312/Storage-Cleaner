package com.phone.cleaner.junk.remover.storage.boost.domain.contact.model

data class ContactHubCounts(
    val duplicateByNameGroupCount: Int = 0,
    val duplicateByNumberGroupCount: Int = 0,
    val duplicateByEmailGroupCount: Int = 0,
    val incompleteNameContactCount: Int = 0,
    val incompleteNumberContactCount: Int = 0,
    val withoutNameContactCount: Int = 0,
    val allContactsCount: Int = 0,
    val backupContactsCount: Int = 0,
) {
    val duplicateGroupTotal: Int
        get() = duplicateByNameGroupCount + duplicateByNumberGroupCount + duplicateByEmailGroupCount

    val incompleteContactTotal: Int
        get() = incompleteNameContactCount + incompleteNumberContactCount + withoutNameContactCount

    fun countFor(entryId: ContactMenuEntryId): Int = when (entryId) {
        ContactMenuEntryId.DUPLICATE_NAMES -> duplicateByNameGroupCount
        ContactMenuEntryId.DUPLICATE_NUMBERS -> duplicateByNumberGroupCount
        ContactMenuEntryId.DUPLICATE_EMAILS -> duplicateByEmailGroupCount
        ContactMenuEntryId.INCOMPLETE_NAMES -> incompleteNameContactCount
        ContactMenuEntryId.INCOMPLETE_NUMBERS -> incompleteNumberContactCount
        ContactMenuEntryId.WITHOUT_NAME -> withoutNameContactCount
        ContactMenuEntryId.ALL_CONTACTS -> allContactsCount
        ContactMenuEntryId.BACKUP_CONTACTS -> backupContactsCount
    }
}
