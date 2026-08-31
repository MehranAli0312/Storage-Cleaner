package com.phone.cleaner.junk.remover.storage.boost.data.contact.local

import android.content.ContentProviderOperation
import android.content.Context
import android.provider.ContactsContract
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.BackedUpContact
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactBackupRestoreResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ContactBackupRestoreDataSource(
    private val appContext: Context,
) {

    suspend fun restoreContacts(contacts: List<BackedUpContact>): ContactBackupRestoreResult =
        withContext(Dispatchers.IO) {
            var restored = 0
            var failed = 0

            contacts.forEach { contact ->
                if (insertContact(contact)) {
                    restored++
                } else {
                    failed++
                }
            }

            ContactBackupRestoreResult(
                restoredCount = restored,
                failedCount = failed,
            )
        }

    private fun insertContact(contact: BackedUpContact): Boolean {
        if (contact.phones.isEmpty() && contact.emails.isEmpty() && contact.displayName.isBlank()) {
            return false
        }

        return runCatching {
            val ops = ArrayList<ContentProviderOperation>()
            ops.add(
                ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
                    .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, null as String?)
                    .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, null as String?)
                    .build(),
            )

            val name = contact.displayName.trim()
            if (name.isNotBlank()) {
                ops.add(
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                        .withValueBackReference(
                            ContactsContract.Data.RAW_CONTACT_ID,
                            RAW_CONTACT_INDEX,
                        )
                        .withValue(
                            ContactsContract.Data.MIMETYPE,
                            ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE,
                        )
                        .withValue(
                            ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME,
                            name,
                        )
                        .build(),
                )
            }

            contact.phones.distinct().forEach { phone ->
                if (phone.isBlank()) return@forEach
                ops.add(
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                        .withValueBackReference(
                            ContactsContract.Data.RAW_CONTACT_ID,
                            RAW_CONTACT_INDEX,
                        )
                        .withValue(
                            ContactsContract.Data.MIMETYPE,
                            ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE,
                        )
                        .withValue(ContactsContract.CommonDataKinds.Phone.NUMBER, phone)
                        .withValue(
                            ContactsContract.CommonDataKinds.Phone.TYPE,
                            ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE,
                        )
                        .build(),
                )
            }

            contact.emails.distinct().forEach { email ->
                if (email.isBlank()) return@forEach
                ops.add(
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                        .withValueBackReference(
                            ContactsContract.Data.RAW_CONTACT_ID,
                            RAW_CONTACT_INDEX,
                        )
                        .withValue(
                            ContactsContract.Data.MIMETYPE,
                            ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE,
                        )
                        .withValue(ContactsContract.CommonDataKinds.Email.ADDRESS, email)
                        .withValue(
                            ContactsContract.CommonDataKinds.Email.TYPE,
                            ContactsContract.CommonDataKinds.Email.TYPE_OTHER,
                        )
                        .build(),
                )
            }

            if (ops.size == 1) return false

            appContext.contentResolver.applyBatch(ContactsContract.AUTHORITY, ops)
            true
        }.getOrDefault(false)
    }

    companion object {
        private const val RAW_CONTACT_INDEX = 0
    }
}
