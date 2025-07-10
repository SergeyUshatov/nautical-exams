package com.sergius.admob.data.di

import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.admanager.AdManagerInterstitialAdLoadCallback
import com.sergius.admob.data.AdManagerInterstitialAdLoadCallbackImpl
import com.sergius.admob.data.InterstitialFullScreenContentCallback
import com.sergius.admob.data.IInterstitialAdManager
import com.sergius.admob.data.InterstitialAdManager
import com.sergius.admob.data.InterstitialAdsCache
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val admobDataModule = module {
    singleOf(::InterstitialAdManager).bind<IInterstitialAdManager>()
    singleOf(::InterstitialFullScreenContentCallback).bind<FullScreenContentCallback>()
    singleOf(::AdManagerInterstitialAdLoadCallbackImpl).bind<AdManagerInterstitialAdLoadCallback>()

    single {
        InterstitialAdsCache(maxSize = 4, expirationTimeMillis = 10000L)
    }
}