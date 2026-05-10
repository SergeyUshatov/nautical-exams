package com.sergius.exam.fakes

import android.content.Context
import com.sergius.admob.data.IAdManager

class AdMobManagerFake: IAdManager {
    override fun preLoadAds(context: Context, adId: String) {
        TODO("Not yet implemented")
    }

    override suspend fun shouldShowAd(): Boolean {
        TODO("Not yet implemented")
    }

    override fun showAd(context: Context, adId: String) {
        TODO("Not yet implemented")
    }

    override fun initialize(context: Context, adId: String) {
        TODO("Not yet implemented")
    }
}