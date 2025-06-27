package com.sergius.admob.data

import android.content.Context
import com.google.android.gms.ads.AdView

interface AdMobManager {
    fun getAdaptiveBanner(context: Context): AdView
    fun preLoadInterstitialAds(context: Context)
    suspend fun shouldShowInterstitialAd(): Boolean
    fun showInterstitialAd(context: Context)
}