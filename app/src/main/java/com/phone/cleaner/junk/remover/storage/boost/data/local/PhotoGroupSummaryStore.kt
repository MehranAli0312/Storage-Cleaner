package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.phone.cleaner.junk.remover.storage.boost.domain.models.PhotoGroupScanKind
import com.phone.cleaner.junk.remover.storage.boost.domain.models.PhotoGroupSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File

class PhotoGroupSummaryStore(
    private val context: Context,
) {

    private val Context.summaryDataStore: DataStore<Preferences> by preferencesDataStore(
        name = "photo_group_summary",
    )

    private val dataStore: DataStore<Preferences>
        get() = context.applicationContext.summaryDataStore

    suspend fun readAll(): Map<PhotoGroupScanKind, PhotoGroupSummary> =
        withContext(Dispatchers.IO) {
            val preferences = runCatching { dataStore.data.first() }.getOrNull()
                ?: return@withContext emptyMap()

            PhotoGroupScanKind.entries.mapNotNull { kind ->
                val itemCount = preferences[countKey(kind)] ?: return@mapNotNull null
                val thumbnailPath = preferences[thumbnailKey(kind)]?.takeIf { path ->
                    File(path).isFile
                }

                kind to PhotoGroupSummary(
                    itemCount = itemCount,
                    totalSizeBytes = preferences[sizeKey(kind)] ?: 0L,
                    thumbnailPath = thumbnailPath,
                )
            }.toMap()
        }

    suspend fun write(kind: PhotoGroupScanKind, summary: PhotoGroupSummary) {
        withContext(Dispatchers.IO) {
            runCatching {
                dataStore.edit { preferences ->
                    preferences[countKey(kind)] = summary.itemCount
                    preferences[sizeKey(kind)] = summary.totalSizeBytes
                    val thumbnailPath = summary.thumbnailPath
                    if (thumbnailPath == null) {
                        preferences.remove(thumbnailKey(kind))
                    } else {
                        preferences[thumbnailKey(kind)] = thumbnailPath
                    }
                }
            }
        }
    }

    private fun countKey(kind: PhotoGroupScanKind) = intPreferencesKey("count_${kind.name}")

    private fun sizeKey(kind: PhotoGroupScanKind) = longPreferencesKey("size_${kind.name}")

    private fun thumbnailKey(kind: PhotoGroupScanKind) =
        stringPreferencesKey("thumbnail_${kind.name}")
}
