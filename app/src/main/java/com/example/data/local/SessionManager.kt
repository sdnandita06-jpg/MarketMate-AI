package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "marketmate_prefs")

class SessionManager(private val context: Context) {
    private object Keys {
        val ACTIVE_USER_ID = longPreferencesKey("active_user_id")
        val DEFAULT_LANGUAGE = stringPreferencesKey("default_language")
        val DEFAULT_PLATFORM = stringPreferencesKey("default_platform")
    }

    val activeUserIdFlow: Flow<Long?> = context.dataStore.data.map { prefs ->
        val id = prefs[Keys.ACTIVE_USER_ID]
        if (id != null && id > 0L) id else null
    }

    val defaultLanguageFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.DEFAULT_LANGUAGE] ?: "English"
    }

    val defaultPlatformFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.DEFAULT_PLATFORM] ?: "Instagram"
    }

    suspend fun setActiveUserId(userId: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_USER_ID] = userId
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.ACTIVE_USER_ID)
        }
    }

    suspend fun setDefaultLanguage(language: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DEFAULT_LANGUAGE] = language
        }
    }

    suspend fun setDefaultPlatform(platform: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DEFAULT_PLATFORM] = platform
        }
    }
}
