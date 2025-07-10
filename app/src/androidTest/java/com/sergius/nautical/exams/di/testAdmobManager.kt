package com.sergius.nautical.exams.di

import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.admanager.AdManagerInterstitialAdLoadCallback
import com.sergius.admob.data.AdManagerInterstitialAdLoadCallbackImpl
import com.sergius.admob.data.InterstitialFullScreenContentCallback
import com.sergius.admob.data.IInterstitialAdManager
import com.sergius.admob.data.InterstitialAdsCache
import com.sergius.nautical.exams.InterstitialAdManagerFake
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val testAdmobDataModule = module {

    singleOf(::InterstitialAdManagerFake).bind<IInterstitialAdManager>()
    singleOf(::AdManagerInterstitialAdLoadCallbackImpl).bind<AdManagerInterstitialAdLoadCallback>()
    singleOf(::InterstitialFullScreenContentCallback).bind<FullScreenContentCallback>()

    single {
        InterstitialAdsCache(maxSize = 4, expirationTimeMillis = 10000L)
    }
}