package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProEntitlement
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
        val RATE_US_SUBMITTED = booleanPreferencesKey("RATE_US_SUBMITTED")
        val RATE_US_PROMPT_COUNT = intPreferencesKey("RATE_US_PROMPT_COUNT")
        val PRO_ENTITLED = booleanPreferencesKey("pro_entitled")
        val PRO_LIFETIME = booleanPreferencesKey("pro_lifetime")
        val PRO_VERIFIED_AT = longPreferencesKey("pro_verified_at")
    }

    suspend fun getProEntitlement(): ProEntitlement =
        context.applicationContext.dataStore.data.map { preferences ->
            ProEntitlement(
                isPro = preferences[AppPreferencesKeys.PRO_ENTITLED] ?: false,
                isLifetime = preferences[AppPreferencesKeys.PRO_LIFETIME] ?: false,
                verifiedAtMillis = preferences[AppPreferencesKeys.PRO_VERIFIED_AT] ?: 0L,
            )
        }.first()

    suspend fun setProEntitlement(entitlement: ProEntitlement) {
        context.applicationContext.dataStore.edit { preferences ->
            preferences[AppPreferencesKeys.PRO_ENTITLED] = entitlement.isPro
            preferences[AppPreferencesKeys.PRO_LIFETIME] = entitlement.isLifetime
            preferences[AppPreferencesKeys.PRO_VERIFIED_AT] = entitlement.verifiedAtMillis
        }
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

    fun getNotificationsEnabled() = context.applicationContext.dataStore.data.map { preferences ->
        preferences[AppPreferencesKeys.NOTIFICATIONS_ENABLED] ?: true
    }

    suspend fun isNotificationsEnabled(): Boolean = getNotificationsEnabled().first()

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.applicationContext.dataStore.edit { preferences ->
            preferences[AppPreferencesKeys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    fun getNotificationPermissionAsked() =
        context.applicationContext.dataStore.data.map { preferences ->
            preferences[AppPreferencesKeys.NOTIFICATION_PERMISSION_ASKED] ?: false
        }

    suspend fun setNotificationPermissionAsked(asked: Boolean) {
        context.applicationContext.dataStore.edit { preferences ->
            preferences[AppPreferencesKeys.NOTIFICATION_PERMISSION_ASKED] = asked
        }
    }

    fun getRateUsSubmitted() = context.applicationContext.dataStore.data.map { preferences ->
        preferences[AppPreferencesKeys.RATE_US_SUBMITTED] ?: false
    }

    suspend fun setRateUsSubmitted(submitted: Boolean) {
        context.applicationContext.dataStore.edit { preferences ->
            preferences[AppPreferencesKeys.RATE_US_SUBMITTED] = submitted
        }
    }

    fun getRateUsPromptCount() = context.applicationContext.dataStore.data.map { preferences ->
        preferences[AppPreferencesKeys.RATE_US_PROMPT_COUNT] ?: 0
    }

    suspend fun incrementRateUsPromptCount() {
        context.applicationContext.dataStore.edit { preferences ->
            val current = preferences[AppPreferencesKeys.RATE_US_PROMPT_COUNT] ?: 0
            preferences[AppPreferencesKeys.RATE_US_PROMPT_COUNT] = current + 1
        }
    }
}
