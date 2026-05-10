package com.sergius.nautical.exams.di

import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.admanager.AdManagerInterstitialAdLoadCallback
import com.sergius.admob.data.interstitial.AdManagerInterstitialAdLoadCallbackImpl
import com.sergius.admob.data.interstitial.InterstitialFullScreenContentCallback
import com.sergius.admob.data.IAdManager
import com.sergius.admob.data.interstitial.InterstitialAdsCache
import com.sergius.nautical.exams.InterstitialAdManagerFake
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val testAdmobDataModule = module {

    singleOf(::InterstitialAdManagerFake).bind<IAdManager>()
    singleOf(::AdManagerInterstitialAdLoadCallbackImpl).bind<AdManagerInterstitialAdLoadCallback>()
    singleOf(::InterstitialFullScreenContentCallback).bind<FullScreenContentCallback>()

    single {
        InterstitialAdsCache(maxSize = 4, expirationTimeMillis = 10000L)
    }
}