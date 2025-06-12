package com.sergius.exam.fakes

import android.content.Context
import com.google.android.gms.ads.AdView
import com.sergius.admob.data.AdMobManager

class AdMobManagerFake: AdMobManager {
    override fun getAdaptiveBanner(context: Context): AdView {
        TODO("Not yet implemented")
    }

    override fun preLoadInterstitialAds(context: Context) {
        TODO("Not yet implemented")
    }

    override suspend fun shouldShowInterstitialAd(): Boolean {
        TODO("Not yet implemented")
    }

    override fun showInterstitialAd(context: Context) {
        TODO("Not yet implemented")
    }
}