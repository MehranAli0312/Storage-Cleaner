package com.phone.cleaner.junk.remover.storage.boost.data.contact.local

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.BackedUpContact
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactBackupDetail
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactBackupSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class ContactBackupFileStore(
    private val appContext: Context,
) {

    private val backupDir: File
        get() = File(appContext.filesDir, BACKUP_DIR_NAME).also { it.mkdirs() }

    private val manifestFile: File
        get() = File(backupDir, MANIFEST_FILE_NAME)

    suspend fun listSummaries(): List<ContactBackupSummary> = withContext(Dispatchers.IO) {
        readManifest().sortedByDescending { it.createdAtMillis }
    }

    suspend fun getBackupCount(): Int = withContext(Dispatchers.IO) {
        readManifest().size
    }

    suspend fun readDetail(backupId: String): ContactBackupDetail? = withContext(Dispatchers.IO) {
        val summary = readManifest().firstOrNull { it.id == backupId } ?: return@withContext null
        val file = File(backupDir, backupFileName(backupId))
        if (!file.exists()) return@withContext null
        val json = JSONObject(file.readText())
        val contacts = json.getJSONArray(KEY_CONTACTS).toBackedUpContacts()
        ContactBackupDetail(summary = summary, contacts = contacts)
    }

    suspend fun writeBackup(
        contacts: List<BackedUpContact>,
        createdAtMillis: Long = System.currentTimeMillis(),
    ): ContactBackupSummary = withContext(Dispatchers.IO) {
        val id = UUID.randomUUID().toString()
        val summary = ContactBackupSummary(
            id = id,
            createdAtMillis = createdAtMillis,
            contactCount = contacts.size,
        )

        val payload = JSONObject()
            .put(KEY_ID, id)
            .put(KEY_CREATED_AT, createdAtMillis)
            .put(KEY_CONTACTS, contacts.toJsonArray())

        File(backupDir, backupFileName(id)).writeText(payload.toString())

        val manifest = readManifest().toMutableList()
        manifest.add(summary)
        writeManifest(manifest)
        summary
    }

    /**
     * Removes the payload file and its manifest entry. Returns false when the id is unknown.
     * The manifest is rewritten even if the payload file is already gone, so a partially
     * deleted backup can never linger as a phantom row in the list.
     */
    suspend fun deleteBackup(backupId: String): Boolean = withContext(Dispatchers.IO) {
        val manifest = readManifest()
        if (manifest.none { it.id == backupId }) return@withContext false

        File(backupDir, backupFileName(backupId)).delete()
        writeManifest(manifest.filterNot { it.id == backupId })
        true
    }

    private fun readManifest(): List<ContactBackupSummary> {
        if (!manifestFile.exists()) return emptyList()
        return runCatching {
            val array = JSONObject(manifestFile.readText()).getJSONArray(KEY_BACKUPS)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    add(
                        ContactBackupSummary(
                            id = item.getString(KEY_ID),
                            createdAtMillis = item.getLong(KEY_CREATED_AT),
                            contactCount = item.getInt(KEY_CONTACT_COUNT),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun writeManifest(backups: List<ContactBackupSummary>) {
        val array = JSONArray()
        backups.forEach { summary ->
            array.put(
                JSONObject()
                    .put(KEY_ID, summary.id)
                    .put(KEY_CREATED_AT, summary.createdAtMillis)
                    .put(KEY_CONTACT_COUNT, summary.contactCount),
            )
        }
        manifestFile.writeText(JSONObject().put(KEY_BACKUPS, array).toString())
    }

    private fun backupFileName(backupId: String) = "$backupId$BACKUP_FILE_SUFFIX"

    private fun List<BackedUpContact>.toJsonArray(): JSONArray {
        val array = JSONArray()
        forEach { contact ->
            array.put(
                JSONObject()
                    .put(KEY_DISPLAY_NAME, contact.displayName)
                    .put(KEY_PHONES, JSONArray(contact.phones))
                    .put(KEY_EMAILS, JSONArray(contact.emails)),
            )
        }
        return array
    }

    private fun JSONArray.toBackedUpContacts(): List<BackedUpContact> {
        return buildList {
            for (index in 0 until length()) {
                val item = getJSONObject(index)
                add(
                    BackedUpContact(
                        displayName = item.optString(KEY_DISPLAY_NAME, ""),
                        phones = item.optJSONArray(KEY_PHONES).toStringList(),
                        emails = item.optJSONArray(KEY_EMAILS).toStringList(),
                    ),
                )
            }
        }
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (index in 0 until length()) {
                val value = optString(index).trim()
                if (value.isNotBlank()) add(value)
            }
        }
    }

    companion object {
        private const val BACKUP_DIR_NAME = "contact_backups"
        private const val MANIFEST_FILE_NAME = "manifest.json"
        private const val BACKUP_FILE_SUFFIX = ".json"
        private const val KEY_BACKUPS = "backups"
        private const val KEY_ID = "id"
        private const val KEY_CREATED_AT = "createdAtMillis"
        private const val KEY_CONTACT_COUNT = "contactCount"
        private const val KEY_CONTACTS = "contacts"
        private const val KEY_DISPLAY_NAME = "displayName"
        private const val KEY_PHONES = "phones"
        private const val KEY_EMAILS = "emails"
    }
}
