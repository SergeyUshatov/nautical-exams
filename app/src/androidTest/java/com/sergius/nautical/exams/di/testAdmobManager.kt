package com.sergius.nautical.exams.di

import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.OnUserEarnedRewardListener
import com.google.android.gms.ads.admanager.AdManagerInterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.sergius.admob.data.AdCache
import com.sergius.admob.data.interstitial.AdManagerInterstitialAdLoadCallbackImpl
import com.sergius.admob.data.interstitial.InterstitialFullScreenContentCallback
import com.sergius.admob.data.IAdManager
import com.sergius.admob.data.interstitial.InterstitialAdsCache
import com.sergius.admob.data.rewarded.RewardedAdEarnedRewardListener
import com.sergius.admob.data.rewarded.RewardedAdLoadCallbackImpl
import com.sergius.admob.data.rewarded.RewardedAdManager
import com.sergius.admob.data.rewarded.RewardedAdsCache
import com.sergius.admob.data.rewarded.RewardedFullScreenContentCallback
import com.sergius.nautical.exams.InterstitialAdManagerFake
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val testAdmobDataModule = module {

    singleOf(::InterstitialAdManagerFake).bind<IAdManager>()
    singleOf(::AdManagerInterstitialAdLoadCallbackImpl).bind<AdManagerInterstitialAdLoadCallback>()
    singleOf(::InterstitialFullScreenContentCallback).bind<FullScreenContentCallback>()

    single {
        InterstitialAdsCache()
    }
}

val testRewardedAdmobDataModule = module {
    singleOf(::RewardedAdsCache).bind<AdCache<RewardedAd>>()
    singleOf(::RewardedAdManager).bind<IAdManager>()
    singleOf(::RewardedFullScreenContentCallback).bind<FullScreenContentCallback>()
    singleOf(::RewardedAdLoadCallbackImpl).bind<RewardedAdLoadCallback>()
    singleOf(::RewardedAdEarnedRewardListener).bind<OnUserEarnedRewardListener>()
}