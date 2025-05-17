package com.sergius.core.data.auth

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sergius.core.domain.AuthInfo
import com.sergius.core.domain.SessionStorage
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val KEY_AUTH_INFO = stringPreferencesKey("key_auth_info")

class EncryptedSessionStorage(
    private val dataStore: DataStore<Preferences>,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
): SessionStorage {

    override suspend fun fetch(): AuthInfo? {
        return withContext(dispatcher) {
            dataStore.data
                .map { preferences ->
                    preferences[KEY_AUTH_INFO]
                }.first()?.let {
                Json.decodeFromString<AuthInfoSerializable>(it).toAuthInfo()
            }
        }
    }

    override suspend fun save(info: AuthInfo?) {
        withContext(dispatcher) {
            if(info == null) {
                dataStore.edit { preferences ->
                    preferences.remove(KEY_AUTH_INFO)
                }
                return@withContext
            }

            val json = Json.encodeToString(info.toAuthInfoSerializable())
            dataStore.edit { preferences ->
                preferences[KEY_AUTH_INFO] = json
            }
        }
    }
}