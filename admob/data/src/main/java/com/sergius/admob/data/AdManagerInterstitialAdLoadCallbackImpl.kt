package com.sergius.admob.data

import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.admanager.AdManagerInterstitialAd
import com.google.android.gms.ads.admanager.AdManagerInterstitialAdLoadCallback
import timber.log.Timber

private const val TAG = "AdManagerInterstitialAdLoadCallbackImpl"
class AdManagerInterstitialAdLoadCallbackImpl(
    private val cache: InterstitialAdsCache,
    private val fullScreenContentCallback: FullScreenContentCallback
): AdManagerInterstitialAdLoadCallback() {
    override fun onAdLoaded(ad: AdManagerInterstitialAd) {
        Timber.d("$TAG: Interstitial ad loaded successfully.")
        cache.add(ad)
        ad.fullScreenContentCallback = fullScreenContentCallback
    }

    override fun onAdFailedToLoad(error: LoadAdError) {
        Timber.w("$TAG: Interstitial ad failed to load ad: ${error.code} - ${error.message}")
    }
}