package com.sergius.exam.network.di

import com.sergius.core.domain.exam.RemoteExamDataSource
import com.sergius.exam.network.KtorRemoteExamDataSource
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val networkModule = module {
    singleOf(::KtorRemoteExamDataSource).bind<RemoteExamDataSource>()
}