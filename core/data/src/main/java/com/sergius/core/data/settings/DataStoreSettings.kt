package com.sergius.core.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sergius.core.data.BuildConfig
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.exam.ExamCategory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

private val ACTIVE_EXAM_CATEGORY = stringPreferencesKey("active_exam_category")
private val ACTIVE_USER = stringPreferencesKey("active_user")
private val AD_COOLDOWN_PERIOD = longPreferencesKey("ad_cooldown_period")
private val AD_LAST_SHOWN_TIMESTAMP = longPreferencesKey("ad_last_shown_timestamp")

class DataStoreSettings(
    private val dataStore: DataStore<Preferences>,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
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

    override suspend fun saveSelectedCategory(examCategory: ExamCategory) {
        dataStore.edit { preferences ->
            preferences[ACTIVE_EXAM_CATEGORY] = examCategory.name
        }
    }

    override suspend fun getCurrentUserId(): String {
        return withContext(dispatcher) {
            dataStore.data
                .map { preferences ->
                    preferences[ACTIVE_USER] ?: ""
                }.first()
        }
    }

    override suspend fun saveCurrentUserId(userId: String) {
        dataStore.edit { preferences ->
            preferences[ACTIVE_USER] = userId
        }
    }

    override suspend fun clearCurrentUserId() {
        withContext(dispatcher) {
            dataStore.edit { preferences ->
                preferences.remove(ACTIVE_USER)
            }
        }
    }

    override suspend fun saveAdCooldownPeriod(adCooldownPeriod: Long) {
        dataStore.edit { preferences ->
            preferences[AD_COOLDOWN_PERIOD] = adCooldownPeriod.toLong()
        }
    }

    override suspend fun getAdCooldownPeriod(): Long {
        return withContext(dispatcher) {
            dataStore.data
                .map { preferences ->
                    preferences[AD_COOLDOWN_PERIOD] ?: BuildConfig.AD_COOLDOWN_PERIOD
                }.first()
        }
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun saveLastAdShownTime() {
        dataStore.edit { preferences ->
            preferences[AD_LAST_SHOWN_TIMESTAMP] = Clock.System.now().toEpochMilliseconds()
        }
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun getLastAdShownTime(): Instant {
        return withContext(dispatcher) {
            dataStore.data
                .map { preferences ->
                    (preferences[AD_LAST_SHOWN_TIMESTAMP] ?: 0L)
                        .let { Instant.fromEpochMilliseconds(it) }
                }.first()
        }
    }
}