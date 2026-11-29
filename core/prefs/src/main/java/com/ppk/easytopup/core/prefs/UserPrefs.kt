package com.ppk.easytopup.core.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

enum class AppearanceMode { System, Light, Dark }

data class CachedUserBalance(
    val balanceMmk: Long,
    val syncedAtMillis: Long,
)

class UserPrefs(private val dataStore: DataStore<Preferences>) {
    val appearance: Flow<AppearanceMode> = dataStore.data.map { prefs ->
        when (prefs[Keys.appearance]) {
            "light" -> AppearanceMode.Light
            "dark" -> AppearanceMode.Dark
            else -> AppearanceMode.System
        }
    }

    val languageTag: Flow<String> = dataStore.data.map { it[Keys.language] ?: "en" }

    fun userBalance(userId: String): Flow<CachedUserBalance?> = dataStore.data.map { prefs ->
        val balance = prefs[Keys.balanceMmk(userId)] ?: return@map null
        val syncedAt = prefs[Keys.balanceSyncedAt(userId)] ?: return@map null
        CachedUserBalance(balanceMmk = balance, syncedAtMillis = syncedAt)
    }

    suspend fun setAppearance(mode: AppearanceMode) {
        dataStore.edit { prefs ->
            prefs[Keys.appearance] = when (mode) {
                AppearanceMode.System -> "system"
                AppearanceMode.Light -> "light"
                AppearanceMode.Dark -> "dark"
            }
        }
    }

    suspend fun setLanguage(tag: String) {
        dataStore.edit { it[Keys.language] = tag }
    }

    suspend fun peekUserBalance(userId: String): CachedUserBalance? = userBalance(userId).first()

    suspend fun saveUserBalance(userId: String, balance: CachedUserBalance) {
        dataStore.edit { prefs ->
            prefs[Keys.balanceMmk(userId)] = balance.balanceMmk
            prefs[Keys.balanceSyncedAt(userId)] = balance.syncedAtMillis
        }
    }

    suspend fun clearUserBalance(userId: String) {
        dataStore.edit { prefs ->
            prefs.remove(Keys.balanceMmk(userId))
            prefs.remove(Keys.balanceSyncedAt(userId))
        }
    }

    private object Keys {
        val appearance = stringPreferencesKey("appearance")
        val language = stringPreferencesKey("language")
        fun balanceMmk(userId: String) = longPreferencesKey("user_balance_mmk_$userId")
        fun balanceSyncedAt(userId: String) = longPreferencesKey("user_balance_synced_at_$userId")
    }
}
