package com.sergius.admob.data

import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.LoadAdError
import timber.log.Timber

private const val TAG = "ExamsBannerAdListener"

class ExamsBannerAdListener : AdListener() {
    override fun onAdLoaded() {
        Timber.i("$TAG: Banner ad loaded successfully.")
    }

    override fun onAdClosed() {
        Timber.i("$TAG: Banner ad closed.")
    }

    override fun onAdOpened() {
        Timber.i("$TAG: Banner ad opened.")
    }

    override fun onAdClicked() {
        Timber.i("$TAG: Banner ad clicked.")
    }

    override fun onAdFailedToLoad(error: LoadAdError) {
        Timber.i("$TAG: Banner ad failed to load ad: ${error.code} - ${error.message}")
    }

    override fun onAdImpression() {
        Timber.i("$TAG: Banner ad impression recorded.")
    }
}