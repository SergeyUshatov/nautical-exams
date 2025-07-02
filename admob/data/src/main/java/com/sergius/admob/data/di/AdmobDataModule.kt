package com.sergius.admob.data.di

import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.sergius.admob.data.IInterstitialAdManager
import com.sergius.admob.data.InterstitialAdManager
import com.sergius.admob.data.ExamInterstitialAdLoadCallback
import com.sergius.admob.data.ExamsBannerAdListener
import com.sergius.admob.data.ExamsInterstitialFullScreenContentCallback
import com.sergius.admob.data.InterstitialAdsCache
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val admobDataModule = module {

    singleOf(::ExamsBannerAdListener).bind<AdListener>()
    singleOf(::InterstitialAdManager).bind<IInterstitialAdManager>()
    singleOf(::ExamsInterstitialFullScreenContentCallback).bind<FullScreenContentCallback>()
    singleOf(::ExamInterstitialAdLoadCallback).bind<InterstitialAdLoadCallback>()
    singleOf(::ExamsInterstitialFullScreenContentCallback).bind<FullScreenContentCallback>()

    single {
        InterstitialAdsCache(maxSize = 4, expirationTimeMillis = 10000L)
    }
}