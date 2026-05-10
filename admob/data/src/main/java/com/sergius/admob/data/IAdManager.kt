package com.sergius.admob.data

import android.content.Context
import com.google.android.gms.ads.OnUserEarnedRewardListener

interface IAdManager {
    fun preLoadAds(context: Context, adId: String)
    suspend fun shouldShowAd(): Boolean
    fun showAd(context: Context, adId: String)
    fun initialize(context: Context, adId: String)
    fun clearListener()
    fun setListener(listener: OnUserEarnedRewardListener)
}