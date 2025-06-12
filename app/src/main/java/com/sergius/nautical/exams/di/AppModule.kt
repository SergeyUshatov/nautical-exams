package com.sergius.nautical.exams.di

import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import com.sergius.nautical.exams.MainViewModel
import com.sergius.nautical.exams.NauticalExamsApp
import com.sergius.nautical.exams.Navigator
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single<CoroutineScope> {
        (androidApplication() as NauticalExamsApp).applicationScope
    }

    single<CoroutineDispatcher> {
        (androidApplication() as NauticalExamsApp).dispatcher
    }

    single<FirebaseAnalytics> { Firebase.analytics }

    single { Navigator() }

    viewModelOf(::MainViewModel)
}