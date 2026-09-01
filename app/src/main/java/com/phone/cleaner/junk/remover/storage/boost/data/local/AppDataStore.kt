package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class AppDataStore(private val context: Context) {

    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ai_app")

    private object AppPreferencesKeys {
        val IS_ON_SPLASH_FIRST_RUN = booleanPreferencesKey("IS_ON_SPLASH_FIRST_RUN")
        val DARK_MODE = booleanPreferencesKey("DARK_MODE")
        val Language = stringPreferencesKey("Language")
        val SKIP_PROCESS_MANAGER_START_INTRO =
            booleanPreferencesKey("SKIP_PROCESS_MANAGER_START_INTRO")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("NOTIFICATIONS_ENABLED")
        val NOTIFICATION_PERMISSION_ASKED = booleanPreferencesKey("NOTIFICATION_PERMISSION_ASKED")
    }

    fun readOnBoardStatus() = context.applicationContext.dataStore.data.map { preferences ->
        preferences[AppPreferencesKeys.IS_ON_SPLASH_FIRST_RUN] ?: true
    }

    suspend fun writeOnBoardStatus() {
        context.applicationContext.dataStore.edit { preferences ->
            preferences[AppPreferencesKeys.IS_ON_SPLASH_FIRST_RUN] = false
        }
    }

    fun getDarkMode() = context.applicationContext.dataStore.data.map { preferences ->
        preferences[AppPreferencesKeys.DARK_MODE] ?: true
    }

    suspend fun setDarkMode(isDarkMode: Boolean) {
        context.applicationContext.dataStore.edit { preferences ->
            preferences[AppPreferencesKeys.DARK_MODE] = isDarkMode
        }
    }

    fun getLanguageCode() = context.applicationContext.dataStore.data.map { preferences ->
        preferences[AppPreferencesKeys.Language] ?: "en"
    }

    suspend fun setLanguageCode(languageCode: String) {
        context.applicationContext.dataStore.edit { preferences ->
            preferences[AppPreferencesKeys.Language] = languageCode
        }
    }

    fun skipProcessManagerStartIntro() =
        context.applicationContext.dataStore.data.map { preferences ->
            preferences[AppPreferencesKeys.SKIP_PROCESS_MANAGER_START_INTRO] ?: false
        }

    suspend fun setSkipProcessManagerStartIntro(skip: Boolean) {
        context.applicationContext.dataStore.edit { preferences ->
            preferences[AppPreferencesKeys.SKIP_PROCESS_MANAGER_START_INTRO] = skip
        }
    }

    /**
     * The user's own consent to daily notifications, on until they turn it off.
     *
     * It defaults to on because the switch in Settings shows on for a fresh install; once
     * the user moves it, this is what remembers the position across launches, and every
     * post is gated on it.
     */
    fun getNotificationsEnabled() = context.applicationContext.dataStore.data.map { preferences ->
        preferences[AppPreferencesKeys.NOTIFICATIONS_ENABLED] ?: true
    }

    /** One read for callers outside composition — the worker, the scheduler, the poster. */
    suspend fun isNotificationsEnabled(): Boolean = getNotificationsEnabled().first()

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.applicationContext.dataStore.edit { preferences ->
            preferences[AppPreferencesKeys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    /**
     * Whether the Android 13+ system dialog has been shown.
     *
     * The platform only lets an app raise it once; asking again silently does nothing, so
     * everything after the first refusal has to route the user to system settings instead.
     */
    fun getNotificationPermissionAsked() =
        context.applicationContext.dataStore.data.map { preferences ->
            preferences[AppPreferencesKeys.NOTIFICATION_PERMISSION_ASKED] ?: false
        }

    suspend fun setNotificationPermissionAsked(asked: Boolean) {
        context.applicationContext.dataStore.edit { preferences ->
            preferences[AppPreferencesKeys.NOTIFICATION_PERMISSION_ASKED] = asked
        }
    }
}
