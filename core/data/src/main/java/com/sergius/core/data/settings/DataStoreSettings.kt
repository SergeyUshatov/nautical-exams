package com.sergius.core.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.exam.ExamCategory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val ACTIVE_EXAM_CATEGORY = stringPreferencesKey("active_exam_category")
private val ACTIVE_USER = stringPreferencesKey("active_user")

class DataStoreSettings(
    private val dataStore: DataStore<Preferences>,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : AppSettings {

    override suspend fun getSelectedCategory(): ExamCategory {
        return withContext(dispatcher) {
            val examCategory = dataStore.data
                .map { preferences ->
                    preferences[ACTIVE_EXAM_CATEGORY] ?: "PNB"
                }.first()

            ExamCategory.valueOf(examCategory)
        }
    }

    override suspend fun saveSelectedCategory(examCategory: ExamCategory) = coroutineScope {
        withContext(dispatcher) {
            dataStore.edit { preferences ->
                preferences[ACTIVE_EXAM_CATEGORY] = examCategory.name
            }
        }
        Unit
    }

    override suspend fun getCurrentUserId(): String {
        return withContext(dispatcher) {
            dataStore.data
                .map { preferences ->
                    preferences[ACTIVE_USER] ?: ""
                }.first()
        }
    }

    override suspend fun saveCurrentUserId(userId: String) = coroutineScope {
        withContext(dispatcher) {
            dataStore.edit { preferences ->
                preferences[ACTIVE_USER] = userId
            }
        }
        Unit
    }

    override suspend fun clearCurrentUserId() {
        withContext(dispatcher) {
            dataStore.edit { preferences ->
                preferences.remove(ACTIVE_USER)
            }
        }
    }
}