package com.sergius.admob.data

import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.sergius.core.domain.AppSettings
import timber.log.Timber

private const val TAG = "ExamInterstitialAdLoadCallback"

class ExamInterstitialAdLoadCallback(
    private val cache: InterstitialAdsCache,
    private val fullScreenContentCallback: FullScreenContentCallback
) : InterstitialAdLoadCallback() {
    override fun onAdLoaded(ad: InterstitialAd) {
        Timber.d("$TAG: Interstitial ad loaded successfully.")
        cache.add(ad)
        ad.fullScreenContentCallback = fullScreenContentCallback
    }

    override fun onAdFailedToLoad(error: LoadAdError) {
        Timber.w("$TAG: Interstitial ad failed to load ad: ${error.code} - ${error.message}")
    }
}