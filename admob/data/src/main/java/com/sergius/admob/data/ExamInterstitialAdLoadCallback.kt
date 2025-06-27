package com.sergius.admob.data

import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.sergius.core.domain.AppSettings
import timber.log.Timber

private const val TAG = "ExamInterstitialAdLoadCallback"

class ExamInterstitialAdLoadCallback(
    private val appSettings: AppSettings,
    private val deque: InterstitialAdsCache
) : InterstitialAdLoadCallback() {
    override fun onAdLoaded(ad: InterstitialAd) {
        Timber.i("$TAG: Interstitial ad loaded successfully.")
        deque.add(ad)
        ad.fullScreenContentCallback = ExamsInterstitialFullScreenContentCallback(appSettings = appSettings)
    }

    override fun onAdFailedToLoad(error: LoadAdError) {
        Timber.i("$TAG: Interstitial ad failed to load ad: ${error.code} - ${error.message}")
    }
}