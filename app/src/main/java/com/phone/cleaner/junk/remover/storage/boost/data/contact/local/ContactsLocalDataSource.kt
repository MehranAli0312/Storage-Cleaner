package com.phone.cleaner.junk.remover.storage.boost.data.contact.local

import android.content.ContentUris
import android.content.Context
import android.database.ContentObserver
import android.database.Cursor
import android.os.Handler
import android.os.Looper
import android.net.Uri
import android.provider.ContactsContract
import com.phone.cleaner.junk.remover.storage.boost.data.contact.ContactPermissionHelper
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.BackedUpContact
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.currentCoroutineContext
import java.util.concurrent.atomic.AtomicBoolean

class ContactsLocalDataSource(
    private val appContext: Context,
) {

    private companion object {
        const val CONTACT_BATCH_SIZE = 120
    }

    private val observerRegistered = AtomicBoolean(false)

    fun hasReadPermission(): Boolean = ContactPermissionHelper.hasReadContacts(appContext)

    fun hasWritePermission(): Boolean = ContactPermissionHelper.hasWriteContacts(appContext)

    /**
     * Notifies [onChange] whenever the contacts provider changes (edits from the system app,
     * a sync adapter, our own deletes), so cached snapshots never go stale.
     *
     * The provider rejects observers outright while READ_CONTACTS is missing, so registration is
     * skipped until the permission is there. Callers retry on every read, which means the observer
     * attaches on the first load after the user grants access. Returns whether it is now attached.
     */
    fun registerContactChangeObserver(onChange: () -> Unit): Boolean {
        if (observerRegistered.get()) return true
        if (!hasReadPermission()) return false
        if (!observerRegistered.compareAndSet(false, true)) return true

        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) = onChange()
        }
        return runCatching {
            appContext.contentResolver.registerContentObserver(
                ContactsContract.Contacts.CONTENT_URI,
                true,
                observer,
            )
        }.onFailure {
            // Permission can be revoked between the check and the call, and some OEM providers
            // (Samsung's, for one) reject the observer anyway. Stay unregistered and retry later.
            observerRegistered.set(false)
        }.isSuccess
    }

    /**
     * Contacts reads all funnel through here so a revoked permission degrades to "no rows"
     * instead of taking down the caller with a [SecurityException].
     */
    private fun safeQuery(
        uri: Uri,
        projection: Array<String>,
        selection: String? = null,
        selectionArgs: Array<String>? = null,
        sortOrder: String? = null,
    ): Cursor? = try {
        appContext.contentResolver.query(uri, projection, selection, selectionArgs, sortOrder)
    } catch (_: SecurityException) {
        null
    }

    /**
     * Emits contacts in batches as the cursor reads, so the UI can render progressively
     * without paying a flow emission (and a downstream rebuild) per single row.
     */
    fun streamContactBatches(batchSize: Int = CONTACT_BATCH_SIZE): Flow<List<ContactRecord>> = flow {
        if (!hasReadPermission()) return@flow

        val maps = coroutineScope {
            val phones = async { loadPrimaryPhones() }
            val emails = async { loadPrimaryEmails() }
            val structured = async { loadContactIdsWithStructuredName() }
            ContactLookupMaps(
                phones = phones.await(),
                emails = emails.await(),
                structuredNameIds = structured.await(),
            )
        }
        val phoneResolveCache = mutableMapOf<Long, String?>()
        val projection = contactProjection()

        safeQuery(
            uri = ContactsContract.Contacts.CONTENT_URI,
            projection = projection,
            sortOrder = "${ContactsContract.Contacts.DISPLAY_NAME} COLLATE LOCALIZED ASC",
        )?.use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow(ContactsContract.Contacts._ID)
            val lookupIndex = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.LOOKUP_KEY)
            val nameIndex = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME)
            val photoIndex = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.PHOTO_URI)
            val hasPhoneIndex =
                cursor.getColumnIndexOrThrow(ContactsContract.Contacts.HAS_PHONE_NUMBER)

            var batch = ArrayList<ContactRecord>(batchSize)
            while (cursor.moveToNext()) {
                currentCoroutineContext().ensureActive()
                val id = cursor.getLong(idIndex)
                batch += toContactRecord(
                    id = id,
                    lookupKey = cursor.getString(lookupIndex).orEmpty(),
                    name = cursor.getString(nameIndex)?.trim().orEmpty(),
                    photoUri = cursor.getString(photoIndex),
                    hasPhoneNumber = cursor.getInt(hasPhoneIndex) == 1,
                    maps = maps,
                    phoneResolveCache = phoneResolveCache,
                )
                if (batch.size >= batchSize) {
                    emit(batch)
                    batch = ArrayList(batchSize)
                }
            }
            if (batch.isNotEmpty()) emit(batch)
        }
    }.flowOn(Dispatchers.IO)

    suspend fun deleteContacts(contactIds: Set<Long>): Int = withContext(Dispatchers.IO) {
        if (contactIds.isEmpty()) return@withContext 0
        if (!hasWritePermission()) return@withContext 0

        var deleted = 0
        val resolver = appContext.contentResolver
        contactIds.forEach { contactId ->
            val uri = ContentUris.withAppendedId(ContactsContract.Contacts.CONTENT_URI, contactId)
            val removed = try {
                resolver.delete(uri, null, null)
            } catch (_: SecurityException) {
                0
            }
            if (removed > 0) {
                deleted++
            }
        }
        deleted
    }

    private data class ContactLookupMaps(
        val phones: Map<Long, String>,
        val emails: Map<Long, String>,
        val structuredNameIds: Set<Long>,
    )

    private fun contactProjection(): Array<String> = arrayOf(
        ContactsContract.Contacts._ID,
        ContactsContract.Contacts.LOOKUP_KEY,
        ContactsContract.Contacts.DISPLAY_NAME,
        ContactsContract.Contacts.PHOTO_URI,
        ContactsContract.Contacts.HAS_PHONE_NUMBER,
    )

    private fun toContactRecord(
        id: Long,
        lookupKey: String,
        name: String,
        photoUri: String?,
        hasPhoneNumber: Boolean,
        maps: ContactLookupMaps,
        phoneResolveCache: MutableMap<Long, String?>,
    ): ContactRecord {
        return ContactRecord(
            id = id,
            lookupKey = lookupKey,
            displayName = name,
            primaryPhone = resolvePrimaryPhone(
                contactId = id,
                hasPhoneNumber = hasPhoneNumber,
                bulkPhones = maps.phones,
                cache = phoneResolveCache,
            ),
            primaryEmail = maps.emails[id],
            photoUri = photoUri,
            hasStructuredGivenOrFamily = id in maps.structuredNameIds,
        )
    }

    private fun resolvePrimaryPhone(
        contactId: Long,
        hasPhoneNumber: Boolean,
        bulkPhones: Map<Long, String>,
        cache: MutableMap<Long, String?>,
    ): String? {
        bulkPhones[contactId]?.takeIf { it.isNotBlank() }?.let { return it }
        if (!hasPhoneNumber) return null
        if (contactId in cache) {
            return cache[contactId]?.takeIf { it.isNotBlank() }
        }
        val loaded = loadFirstPhoneForContact(contactId)
        cache[contactId] = loaded
        return loaded?.takeIf { it.isNotBlank() }
    }

    /**
     * Reads phones attached to one aggregate contact (works when bulk Phone URI misses rows).
     */
    private fun loadFirstPhoneForContact(contactId: Long): String? {
        val contactUri = ContentUris.withAppendedId(ContactsContract.Contacts.CONTENT_URI, contactId)
        val dataUri = Uri.withAppendedPath(
            contactUri,
            ContactsContract.Contacts.Data.CONTENT_DIRECTORY,
        )
        safeQuery(
            uri = dataUri,
            projection = arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
            selection = "${ContactsContract.Data.MIMETYPE} = ?",
            selectionArgs = arrayOf(ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE),
            sortOrder = "${ContactsContract.CommonDataKinds.Phone.IS_PRIMARY} DESC",
        )?.use { cursor ->
            val numberIndex =
                cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
            while (cursor.moveToNext()) {
                val number = cursor.getString(numberIndex)?.trim().orEmpty()
                if (number.isNotBlank()) return number
            }
        }
        return null
    }

    /**
     * One pass over [ContactsContract.CommonDataKinds.Phone] — it is already a view over the
     * phone rows of the Data table, so a second Data scan would only repeat the same work.
     * Contacts the bulk pass misses fall back to [loadFirstPhoneForContact] (cached per scan).
     */
    private fun loadPrimaryPhones(): Map<Long, String> {
        val map = mutableMapOf<Long, String>()
        mergePhonesFromPhoneContentUri(map)
        return map
    }

    private fun mergePhonesFromPhoneContentUri(map: MutableMap<Long, String>) {
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
        )
        safeQuery(
            uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection = projection,
        )?.use { cursor ->
            val contactIdIndex =
                cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
            val numberIndex =
                cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)

            while (cursor.moveToNext()) {
                val contactId = cursor.getLong(contactIdIndex)
                val number = cursor.getString(numberIndex)?.trim().orEmpty()
                if (number.isBlank()) continue
                map.putIfAbsent(contactId, number)
            }
        }
    }

    private fun loadContactIdsWithStructuredName(): Set<Long> {
        val ids = mutableSetOf<Long>()
        val projection = arrayOf(
            ContactsContract.Data.CONTACT_ID,
            ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME,
            ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME,
            ContactsContract.CommonDataKinds.StructuredName.MIDDLE_NAME,
        )
        safeQuery(
            uri = ContactsContract.Data.CONTENT_URI,
            projection = projection,
            selection = "${ContactsContract.Data.MIMETYPE} = ?",
            selectionArgs = arrayOf(ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE),
        )?.use { cursor ->
            val contactIdIndex =
                cursor.getColumnIndexOrThrow(ContactsContract.Data.CONTACT_ID)
            val givenIndex =
                cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME)
            val familyIndex =
                cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME)
            val middleIndex =
                cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.StructuredName.MIDDLE_NAME)

            while (cursor.moveToNext()) {
                val given = cursor.getString(givenIndex)?.trim().orEmpty()
                val family = cursor.getString(familyIndex)?.trim().orEmpty()
                val middle = cursor.getString(middleIndex)?.trim().orEmpty()
                if (given.isNotBlank() || family.isNotBlank() || middle.isNotBlank()) {
                    ids.add(cursor.getLong(contactIdIndex))
                }
            }
        }
        return ids
    }

    private fun loadPrimaryEmails(): Map<Long, String> {
        val map = mutableMapOf<Long, String>()
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Email.CONTACT_ID,
            ContactsContract.CommonDataKinds.Email.ADDRESS,
        )
        safeQuery(
            uri = ContactsContract.CommonDataKinds.Email.CONTENT_URI,
            projection = projection,
        )?.use { cursor ->
            val contactIdIndex =
                cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Email.CONTACT_ID)
            val addressIndex =
                cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Email.ADDRESS)

            while (cursor.moveToNext()) {
                val contactId = cursor.getLong(contactIdIndex)
                val address = cursor.getString(addressIndex)?.trim().orEmpty()
                if (address.isBlank()) continue
                map.putIfAbsent(contactId, address)
            }
        }
        return map
    }

    suspend fun exportContactsForBackup(): List<BackedUpContact> = withContext(Dispatchers.IO) {
        if (!hasReadPermission()) return@withContext emptyList()

        val phonesByContactId = loadAllPhonesByContactId()
        val emailsByContactId = loadAllEmailsByContactId()
        val results = mutableListOf<BackedUpContact>()
        val projection = contactProjection()

        safeQuery(
            uri = ContactsContract.Contacts.CONTENT_URI,
            projection = projection,
            sortOrder = "${ContactsContract.Contacts.DISPLAY_NAME} COLLATE LOCALIZED ASC",
        )?.use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow(ContactsContract.Contacts._ID)
            val nameIndex = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idIndex)
                val name = cursor.getString(nameIndex)?.trim().orEmpty()
                val phones = phonesByContactId[id].orEmpty()
                val emails = emailsByContactId[id].orEmpty()
                if (name.isBlank() && phones.isEmpty() && emails.isEmpty()) continue

                results.add(
                    BackedUpContact(
                        displayName = name,
                        phones = phones,
                        emails = emails,
                    ),
                )
            }
        }
        results
    }

    private fun loadAllPhonesByContactId(): Map<Long, List<String>> {
        val map = mutableMapOf<Long, LinkedHashSet<String>>()
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
        )
        safeQuery(
            uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection = projection,
        )?.use { cursor ->
            val contactIdIndex =
                cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
            val numberIndex =
                cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)

            while (cursor.moveToNext()) {
                val contactId = cursor.getLong(contactIdIndex)
                val number = cursor.getString(numberIndex)?.trim().orEmpty()
                if (number.isBlank()) continue
                map.getOrPut(contactId) { linkedSetOf() }.add(number)
            }
        }
        return map.mapValues { (_, numbers) -> numbers.toList() }
    }

    private fun loadAllEmailsByContactId(): Map<Long, List<String>> {
        val map = mutableMapOf<Long, LinkedHashSet<String>>()
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Email.CONTACT_ID,
            ContactsContract.CommonDataKinds.Email.ADDRESS,
        )
        safeQuery(
            uri = ContactsContract.CommonDataKinds.Email.CONTENT_URI,
            projection = projection,
        )?.use { cursor ->
            val contactIdIndex =
                cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Email.CONTACT_ID)
            val addressIndex =
                cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Email.ADDRESS)

            while (cursor.moveToNext()) {
                val contactId = cursor.getLong(contactIdIndex)
                val address = cursor.getString(addressIndex)?.trim().orEmpty()
                if (address.isBlank()) continue
                map.getOrPut(contactId) { linkedSetOf() }.add(address)
            }
        }
        return map.mapValues { (_, emails) -> emails.toList() }
    }
}
