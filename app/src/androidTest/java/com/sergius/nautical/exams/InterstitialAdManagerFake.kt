package com.sergius.nautical.exams

import android.content.Context
import com.sergius.admob.data.IInterstitialAdManager

class InterstitialAdManagerFake: IInterstitialAdManager {

    override fun preLoadInterstitialAds(context: Context, interstitialAdId: String) {
        // doNothing()
    }

    override suspend fun shouldShowInterstitialAd(): Boolean {
        return false
    }

    override fun showInterstitialAd(context: Context, interstitialAdId: String) {
        // doNothing()
    }

    override fun initilize(context: Context, interstitialAdId: String) {
        // doNothing()
    }
}