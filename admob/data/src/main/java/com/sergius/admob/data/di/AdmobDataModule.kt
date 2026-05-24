package com.sergius.admob.data.di

import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.OnUserEarnedRewardListener
import com.google.android.gms.ads.admanager.AdManagerInterstitialAdLoadCallback
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.sergius.admob.data.AdCache
import com.sergius.admob.data.interstitial.AdManagerInterstitialAdLoadCallbackImpl
import com.sergius.admob.data.interstitial.InterstitialFullScreenContentCallback
import com.sergius.admob.data.IAdManager
import com.sergius.admob.data.interstitial.InterstitialAdManager
import com.sergius.admob.data.interstitial.InterstitialAdsCache
import com.sergius.admob.data.rewarded.RewardedAdEarnedRewardListener
import com.sergius.admob.data.rewarded.RewardedAdLoadCallbackImpl
import com.sergius.admob.data.rewarded.RewardedAdManager
import com.sergius.admob.data.rewarded.RewardedAdsCache
import com.sergius.admob.data.rewarded.RewardedFullScreenContentCallback
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val interstitialAdmobDataModule = module {
    singleOf(::InterstitialAdsCache).bind<AdCache<InterstitialAd>>()
    singleOf(::InterstitialAdManager).bind<IAdManager>()
    singleOf(::InterstitialFullScreenContentCallback).bind<FullScreenContentCallback>()
    singleOf(::AdManagerInterstitialAdLoadCallbackImpl).bind<AdManagerInterstitialAdLoadCallback>()
}

val rewardedAdmobDataModule = module {
    singleOf(::RewardedAdsCache).bind<AdCache<RewardedAd>>()
    singleOf(::RewardedAdManager).bind<IAdManager>()
    singleOf(::RewardedFullScreenContentCallback).bind<FullScreenContentCallback>()
    singleOf(::RewardedAdLoadCallbackImpl).bind<RewardedAdLoadCallback>()
    singleOf(::RewardedAdEarnedRewardListener).bind<OnUserEarnedRewardListener>()
}