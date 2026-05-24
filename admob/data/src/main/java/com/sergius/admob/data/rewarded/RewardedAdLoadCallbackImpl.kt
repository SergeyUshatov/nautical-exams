package com.sergius.admob.data.rewarded

import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import timber.log.Timber

private const val TAG = "RewardedAdLoadCallbackImpl"
class RewardedAdLoadCallbackImpl(
    private val cache: RewardedAdsCache,
    private val fullScreenContentCallback: FullScreenContentCallback
): RewardedAdLoadCallback() {
    override fun onAdLoaded(ad: RewardedAd) {
        Timber.d("${TAG}: Rewarded ad loaded successfully.")
        ad.fullScreenContentCallback = fullScreenContentCallback
        cache.add(ad)
    }

    override fun onAdFailedToLoad(error: LoadAdError) {
        Timber.w("${TAG}: Rewarded ad failed to load ad: ${error.code} - ${error.message}")
    }
}