package com.sergius.nautical.exams

import android.content.Context
import com.sergius.admob.data.IAdManager

class InterstitialAdManagerFake: IAdManager {

    override fun preLoadAds(context: Context, adId: String) {
        // doNothing()
    }

    override suspend fun shouldShowAd(): Boolean {
        return false
    }

    override fun showAd(context: Context, adId: String) {
        // doNothing()
    }

    override fun initialize(context: Context, adId: String) {
        // doNothing()
    }
}