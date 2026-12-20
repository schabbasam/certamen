package com.example.certamen.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.certamen.hackatime.domain.api.HackatimeJson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// the one and only data store by this name
private val Context.settingsDataStore: DataStore<Preferences> by
    preferencesDataStore(name = "certamen_settings")

class LocalStore(context: Context) {

    val appContext = context.applicationContext
    private val ProfileKey = stringPreferencesKey("profile_json")

    val profile: Flow<CachedProfile?> =
        appContext.settingsDataStore.data.map { prefs ->
            val raw = prefs[ProfileKey] ?: return@map null // exit early from a lambda
            runCatching { HackatimeJson.decodeFromString<CachedProfile>(raw) }.getOrNull()
        }

    suspend fun saveProfile(profile: CachedProfile) {
        appContext.settingsDataStore.edit { it[ProfileKey] = HackatimeJson.encodeToString(profile) }
    }

    suspend fun clearAllUserData() {
        appContext.settingsDataStore.edit { it.clear() }
    }
}
