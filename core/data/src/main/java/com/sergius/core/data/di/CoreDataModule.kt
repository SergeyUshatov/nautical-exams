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
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = APP_SETTINGS
)

val coreDataModule = module {
    single {
        HttpClientFactory(get()).build()
    }

    single<AppSettings> {
        DataStoreSettings(androidContext().dataStore)
    }

    singleOf(::EncryptedSessionStorage).bind<SessionStorage>()
    singleOf(::OfflineFirstExamRepository).bind<ExamRepository>()
}