package com.ppk.easytopup.feature.auth.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class LocalSession(
    val userId: String,
    val phoneNumber: String,
    val username: String,
)

/** Persists the active local user id/phone/username across process death. */
class LocalSessionStore(
    private val dataStore: DataStore<Preferences>,
) {
    val session: Flow<LocalSession?> = dataStore.data.map { prefs ->
        val userId = prefs[Keys.userId] ?: return@map null
        val phoneNumber = prefs[Keys.phoneNumber] ?: prefs[Keys.legacyEmail] ?: return@map null
        LocalSession(
            userId = userId,
            phoneNumber = phoneNumber,
            username = prefs[Keys.username].orEmpty(),
        )
    }

    suspend fun setSession(userId: String, phoneNumber: String, username: String) {
        dataStore.edit { prefs ->
            prefs[Keys.userId] = userId
            prefs[Keys.phoneNumber] = phoneNumber
            prefs[Keys.username] = username
            prefs.remove(Keys.legacyEmail)
        }
    }

    suspend fun clear() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.userId)
            prefs.remove(Keys.phoneNumber)
            prefs.remove(Keys.username)
            prefs.remove(Keys.legacyEmail)
        }
    }

    private object Keys {
        val userId = stringPreferencesKey("local_session_user_id")
        val phoneNumber = stringPreferencesKey("local_session_phone")
        val username = stringPreferencesKey("local_session_username")
        /** Pre-phone-auth sessions stored email here. */
        val legacyEmail = stringPreferencesKey("local_session_email")
    }
}
