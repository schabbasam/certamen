package com.example.certamen.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.certamen.hackatime.domain.api.HackatimeJson as HJ
import com.example.certamen.hackatime.domain.model.LeaderboardEntry
import com.example.certamen.hackatime.domain.model.LeaderboardPeriod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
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
            runCatching { HJ.decodeFromString<CachedProfile>(raw) }.getOrNull()
        }

    suspend fun saveProfile(profile: CachedProfile) {
        appContext.settingsDataStore.edit { it[ProfileKey] = HJ.encodeToString(profile) }
    }

    suspend fun clearAllUserData() {
        appContext.settingsDataStore.edit { it.clear() }
    }

    // two helper functions
    private fun boardKey(path: String) = stringPreferencesKey("board_${path}_json")

    private fun periodFromApiPath(path: String): LeaderboardPeriod =
        LeaderboardPeriod.entries.firstOrNull { it.apiPath == path } ?: LeaderboardPeriod.Daily

    fun cachedBoard(period: LeaderboardPeriod): Flow<CachedBoard?> =
        appContext.settingsDataStore.data.map { prefs ->
            val raw = prefs[boardKey(period.apiPath)] ?: return@map null
            runCatching { HJ.decodeFromString<CachedBoard>(raw) }.getOrNull()
        }

    suspend fun saveCachedBoard(board: CachedBoard) {
        appContext.settingsDataStore.edit { prefs ->
            prefs[boardKey(board.period)] = HJ.encodeToString(board)
        }
    }

    // ---- friends ----
    private val FriendsKey = stringPreferencesKey("friends_json")

    private fun decodeFriends(raw: String?): List<Friend> =
        raw?.let {
            runCatching {
                HJ.decodeFromString<List<Friend>>(it)
            }
                .getOrNull()
        } ?: emptyList()

    // read the friends list by accessing this
    val friends: Flow<List<Friend>> =
        appContext.settingsDataStore.data.map { prefs ->
            decodeFriends(prefs[FriendsKey])
        }

    suspend fun addFriend(friend: Friend) {
        appContext.settingsDataStore.edit { prefs ->
            val next = addFriend(decodeFriends(prefs[FriendsKey]), friend)
            prefs[FriendsKey] = HJ.encodeToString(next)
        }
    }

    suspend fun removeFriend(id: Long) {
        appContext.settingsDataStore.edit { prefs ->
            val next = removeFriend(decodeFriends(prefs[FriendsKey]), id)
            prefs[FriendsKey] = HJ.encodeToString(next)
        }
    }

    suspend fun syncFriendsFromBoard(entries: List<LeaderboardEntry>) {
        appContext.settingsDataStore.edit { prefs ->
            val current = decodeFriends(prefs[FriendsKey])
            val next = syncFriends(current, entries)
            if (next != current) {
                prefs[FriendsKey] = HJ.encodeToString(next)
            }
        }
    }

    // ---- widgets ----

    // keys
    val WidgetSnapshotKey = stringPreferencesKey("widget_snapshot")
    val WidgetStyleKey = stringPreferencesKey("widget_style")
    val WidgetProjectsKey = stringPreferencesKey("widget_projects")

    val widgetSnapshot: Flow<WidgetSnapshot?> =
        appContext.settingsDataStore.data
            .map { prefs ->
                val raw = prefs[WidgetSnapshotKey] ?: return@map null
                runCatching {
                    HJ.decodeFromString<WidgetSnapshot>(raw)
                }
                    .getOrNull()
            }
            .distinctUntilChanged()

    suspend fun saveWidgetSnapshot(snapshot: WidgetSnapshot) {
        appContext.settingsDataStore.edit { prefs ->
            prefs[WidgetSnapshotKey] = HJ.encodeToString(snapshot)
        }
    }

    suspend fun clearWidgetSnapshot() {
        appContext.settingsDataStore.edit { prefs ->
            prefs.remove(WidgetSnapshotKey)
        }
    }

    val widgetStyle: Flow<WidgetStyle> =
        appContext.settingsDataStore.data
            .map { prefs ->
                val raw = prefs[WidgetStyleKey]
                // the default style is expressive
                WidgetStyle.entries.firstOrNull { it.name == raw } ?: WidgetStyle.Expressive
            }
            .distinctUntilChanged()

    suspend fun setWidgetStyle(style: WidgetStyle) {
        appContext.settingsDataStore.edit { prefs ->
            // style.name is the string of the enum class value (builtin)
            prefs[WidgetStyleKey] = style.name
        }
    }

    val selectedProjects: Flow<List<String>> =
        appContext.settingsDataStore.data
            .map { prefs ->
                val raw = prefs[WidgetProjectsKey]
                raw?.let {
                    runCatching { HJ.decodeFromString<List<String>>(it) }.getOrNull()
                } ?: emptyList()
            }
            .distinctUntilChanged()

    suspend fun setSelectedProjects(names: List<String>) {
        appContext.settingsDataStore.edit { prefs ->
            // reminder: both are a List<String>
            prefs[WidgetProjectsKey] = HJ.encodeToString(names)
        }
    }
}
