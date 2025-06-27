package com.sergius.admob.data

import com.google.android.gms.ads.interstitial.InterstitialAd

class InterstitialAdsCache(val maxSize: Int) {
    private val interstitialAds = ArrayDeque<InterstitialAd>(initialCapacity = maxSize)

    val threshold: Int = maxSize / 2

    fun size() = interstitialAds.size

    fun add(ad: InterstitialAd) {
        if (interstitialAds.size >= maxSize) {
            interstitialAds.removeFirst()
        }
        interstitialAds.addLast(ad)
    }

    fun getAndRemove(): InterstitialAd? {
        return if (interstitialAds.isNotEmpty()) {
            interstitialAds.removeFirst()
        } else {
            null
        }
    }

    fun isEmpty() = interstitialAds.isEmpty()

    fun shouldPreLoadInterstitialAds() = isEmpty() || size() < threshold
}