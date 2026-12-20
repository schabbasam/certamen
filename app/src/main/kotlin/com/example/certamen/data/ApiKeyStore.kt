package com.example.certamen.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// create one DataStore per file name
// the 'by' delegate makes sure that it's the same instance
// accessing it trough context prevents the multiple stores problem
private val Context.apiKeyDataStore: DataStore<Preferences> by
    preferencesDataStore(name = "certamen_key")

class ApiKeyStore(context: Context) {

    private val appContext = context.applicationContext
    private val cipher = ApiKeyCipher()
    private val apiKeyBlob = stringPreferencesKey("api_key_blob")

    suspend fun read(): String? {
        val blob = appContext.apiKeyDataStore.data.map { it[apiKeyBlob] }.first() ?: return null

        val plain = cipher.decrypt(blob)

        if (plain == null) {
            appContext.apiKeyDataStore.edit { it.remove(apiKeyBlob) }
            return null
        }

        return plain
    }

    suspend fun save(key: String) {
        require(key.isNotBlank())
        val blob = cipher.encrypt(key)
        appContext.apiKeyDataStore.edit { it[apiKeyBlob] = blob }
    }

    suspend fun clear() {
        appContext.apiKeyDataStore.edit { it.remove(apiKeyBlob) }
    }
}
