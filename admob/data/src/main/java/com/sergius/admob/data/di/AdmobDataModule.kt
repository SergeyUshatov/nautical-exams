package com.sergius.admob.data.di

import com.google.android.gms.ads.AdListener
import com.sergius.admob.data.AdMobManager
import com.sergius.admob.data.AdMobManagerImpl
import com.sergius.admob.data.ExamsBannerAdListener
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val admobDataModule = module {

    singleOf(::ExamsBannerAdListener).bind<AdListener>()

    singleOf(::AdMobManagerImpl).bind<AdMobManager>()
}