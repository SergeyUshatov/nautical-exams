package com.sergius.nautical.exams

import android.content.Context
import com.google.android.gms.ads.OnUserEarnedRewardListener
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

    override fun clearListener() {
        TODO("Not yet implemented")
    }

    override fun setListener(listener: OnUserEarnedRewardListener) {
        TODO("Not yet implemented")
    }
}