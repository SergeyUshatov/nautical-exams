package com.sergius.admob.data

import android.content.Context

interface IInterstitialAdManager {
    fun preLoadInterstitialAds(context: Context, interstitialAdId: String)
    suspend fun shouldShowInterstitialAd(): Boolean
    fun showInterstitialAd(context: Context, interstitialAdId: String)
    fun initilize(context: Context, interstitialAdId: String)
}