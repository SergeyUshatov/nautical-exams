package com.sergius.admob.data.interstitial

import com.google.android.gms.ads.interstitial.InterstitialAd
import com.sergius.admob.data.AdCache
import timber.log.Timber
import java.util.LinkedList

class InterstitialAdsCache: AdCache<InterstitialAd> {
    private val maxSize: Int = 4
    private val expirationTimeMillis: Long = 600000L
    private val cache = LinkedList<Pair<InterstitialAd, Long>>()

    val threshold: Int = maxSize / 2

    override fun size(): Int {
        evictStaleAds()
        return cache.size
    }

    override fun maxSize(): Int {
        return maxSize
    }

    override fun add(ad: InterstitialAd) {
        evictStaleAds()
        if (cache.size < maxSize) {
            cache.add(Pair(ad, System.currentTimeMillis()))
            Timber.d("Ad added to cache. Current size: ${cache.size}")
        } else {
            Timber.w("Cache is full. Cannot add more ads.")
        }
    }

    override fun getAndRemove(): InterstitialAd? {
        evictStaleAds()
        return if (cache.isNotEmpty()) {
            val first = cache.removeFirst().first
            Timber.d("Ad retrieved from cache. Remaining size: ${cache.size}")
            first
        } else {
            Timber.w("Cache is empty. No ads to retrieve.")
            null
        }
    }

    override fun isEmpty(): Boolean {
        evictStaleAds()
        return cache.isEmpty()
    }

    override fun shouldPreLoadAds(): Boolean {
        evictStaleAds()
        return isEmpty() || size() < threshold
    }

    override fun evictStaleAds() {
        val currentTime = System.currentTimeMillis()
        val iterator = cache.iterator()
        while (iterator.hasNext()) {
            val (_, timestamp) = iterator.next()
            if (currentTime - timestamp > expirationTimeMillis) {
                iterator.remove()
                Timber.d("Stale ad evicted from cache.")
            }
        }
    }
}