package com.sergius.core.data.di

import com.sergius.core.data.auth.EncryptedSessionStorage
import com.sergius.core.data.exam.OfflineFirstExamRepository
import com.sergius.core.data.networking.HttpClientFactory
import com.sergius.core.domain.SessionStorage
import com.sergius.core.domain.exam.ExamRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val coreDataModule = module {
    single {
        HttpClientFactory(get()).build()
    }

    singleOf(::EncryptedSessionStorage).bind<SessionStorage>()
    singleOf(::OfflineFirstExamRepository).bind<ExamRepository>()
}