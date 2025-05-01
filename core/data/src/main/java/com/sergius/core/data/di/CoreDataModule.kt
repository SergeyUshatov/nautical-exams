package com.sergius.core.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.sergius.core.data.auth.EncryptedSessionStorage
import com.sergius.core.data.exam.OfflineFirstExamRepository
import com.sergius.core.data.networking.HttpClientFactory
import com.sergius.core.data.settings.DataStoreSettings
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.SessionStorage
import com.sergius.core.domain.exam.ExamRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

private const val APP_SETTINGS = "app_settings"
private const val SESSION_STORE = "session_store"
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = APP_SETTINGS
)
private val Context.sessionStore: DataStore<Preferences> by preferencesDataStore(
    name = SESSION_STORE
)

val coreDataModule = module {
    single {
        HttpClientFactory(get()).build()
    }

    single<SessionStorage> {
        EncryptedSessionStorage(androidContext().sessionStore)
    }

    single<AppSettings> {
        DataStoreSettings(androidContext().dataStore)
    }

    singleOf(::OfflineFirstExamRepository).bind<ExamRepository>()
}