package com.sergius.nautical_exams.di

import com.sergius.nautical_exams.KoinTestApplication2
import com.sergius.nautical_exams.MainViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val testAppModule = module {
    single<CoroutineDispatcher> {
        (androidApplication() as KoinTestApplication2).dispatcher
    }
    single<CoroutineScope> {
        (androidApplication() as KoinTestApplication2).testApplicationScope
    }

    viewModelOf(::MainViewModel)
}