package com.sergius.exam.fakes

import android.content.Context
import com.sergius.admob.data.IInterstitialAdManager

class AdMobManagerFake: IInterstitialAdManager {
    override fun preLoadInterstitialAds(context: Context, interstitialAdId: String) {
        TODO("Not yet implemented")
    }

    override suspend fun shouldShowInterstitialAd(): Boolean {
        TODO("Not yet implemented")
    }

    override fun showInterstitialAd(context: Context, interstitialAdId: String) {
        TODO("Not yet implemented")
    }

    override fun initilize(context: Context, interstitialAdId: String) {
        TODO("Not yet implemented")
    }
}