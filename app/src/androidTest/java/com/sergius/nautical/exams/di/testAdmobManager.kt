package com.sergius.nautical.exams.di

import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.sergius.admob.data.ExamInterstitialAdLoadCallback
import com.sergius.admob.data.ExamsBannerAdListener
import com.sergius.admob.data.ExamsInterstitialFullScreenContentCallback
import com.sergius.admob.data.IInterstitialAdManager
import com.sergius.admob.data.InterstitialAdsCache
import com.sergius.nautical.exams.InterstitialAdManagerFake
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val testAdmobDataModule = module {

    singleOf(::ExamsBannerAdListener).bind<AdListener>()
    singleOf(::InterstitialAdManagerFake).bind<IInterstitialAdManager>()
    singleOf(::ExamInterstitialAdLoadCallback).bind<InterstitialAdLoadCallback>()
    singleOf(::ExamsInterstitialFullScreenContentCallback).bind<FullScreenContentCallback>()

    single {
        InterstitialAdsCache(maxSize = 4, expirationTimeMillis = 10000L)
    }
}