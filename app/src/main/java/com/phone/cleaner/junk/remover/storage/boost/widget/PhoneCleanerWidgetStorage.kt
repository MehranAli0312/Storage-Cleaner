package com.phone.cleaner.junk.remover.storage.boost.widget

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.phoneCleanerWidgetDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "phone_cleaner_widget",
)

object PhoneCleanerWidgetStorage {

    private val JUNK_SIZE_BYTES = longPreferencesKey("junk_size_bytes")

    suspend fun saveJunkSizeBytes(context: Context, bytes: Long) {
        context.applicationContext.phoneCleanerWidgetDataStore.edit { preferences ->
            preferences[JUNK_SIZE_BYTES] = bytes
        }
    }

    suspend fun getJunkSizeBytes(context: Context): Long {
        return context.applicationContext.phoneCleanerWidgetDataStore.data
            .map { preferences -> preferences[JUNK_SIZE_BYTES] ?: 0L }
            .first()
    }
}
