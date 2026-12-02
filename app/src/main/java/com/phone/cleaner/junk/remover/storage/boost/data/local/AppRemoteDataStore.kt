package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.appRemoteDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ads_remote_config",
)

class AppRemoteDataStore(context: Context) {

    private val dataStore = context.applicationContext.appRemoteDataStore

    suspend fun getBoolean(key: String, default: Boolean): Boolean =
        read(booleanPreferencesKey(key)) ?: default

    suspend fun getLong(key: String, default: Long): Long =
        read(longPreferencesKey(key)) ?: default

    suspend fun putBoolean(key: String, value: Boolean) {
        write(booleanPreferencesKey(key), value)
    }

    suspend fun putLong(key: String, value: Long) {
        write(longPreferencesKey(key), value)
    }

    private suspend inline fun <reified T> read(key: Preferences.Key<T>): T? =
        dataStore.data.first().asMap()[key] as? T

    private suspend fun <T> write(key: Preferences.Key<T>, value: T) {
        dataStore.edit { preferences -> preferences[key] = value }
    }
}
