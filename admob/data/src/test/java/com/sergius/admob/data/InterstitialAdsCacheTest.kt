package com.sergius.admob.data

import com.sergius.admob.data.interstitial.InterstitialAdsCache
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class InterstitialAdsCacheTest {

    private lateinit var cache: InterstitialAdsCache
    private val maxSize = 5
    private val expirationTimeMillis = 500L
    private val delayMillis = expirationTimeMillis + 100L

    @BeforeEach
    fun setUp() {
        cache = InterstitialAdsCache(maxSize = maxSize, expirationTimeMillis = expirationTimeMillis)
    }

    @Test
    fun `test queue is empty when initialized`() {
        assertTrue(cache.isEmpty())
    }

    @Test
    fun `test size returns correct number of ads`() {
        cache.add(InterstitialAdFake())
        cache.add(InterstitialAdFake())

        assertEquals(2, cache.size())
    }

    @Test
    fun `test add ad to the queue`() {
        cache.add(InterstitialAdFake())

        assertFalse(cache.isEmpty())
    }

    @Test
    fun `test retrieve ad from the queue`() {
        val ad = InterstitialAdFake()
        cache.add(ad)
        val retrievedAd = cache.getAndRemove()

        assertEquals(ad, retrievedAd)
        assertTrue(cache.isEmpty())
    }

    @Test
    fun `test add does not exceed maxSize`() {
        repeat(cache.maxSize + 1) {
            cache.add(InterstitialAdFake())
        }

        assertTrue(cache.size() <= maxSize)
    }

    @Test
    fun `test shouldPreLoadInterstitialAds returns true when cache is empty`() {
        Assertions.assertTrue(cache.shouldPreLoadAds())
    }

    @Test
    fun `test shouldPreLoadInterstitialAds returns true when cache size is less than half of maxSize`() {
        cache.add(InterstitialAdFake())

        Assertions.assertTrue(cache.shouldPreLoadAds())
    }

    @Test
    fun `test shouldPreLoadInterstitialAds returns false when cache size is greater than or equal to half of maxSize`() {
        repeat(cache.threshold) {
            cache.add(InterstitialAdFake())
        }

        Assertions.assertFalse(cache.shouldPreLoadAds())
    }

    @Test
    fun `test evictStaleAds removes expired ads`() {
        runBlocking {
            cache.add(InterstitialAdFake())
            delay(delayMillis)

            Assertions.assertTrue(cache.isEmpty())
        }
    }

    @Test
    fun `test getAndRemove returns null when all ads are expired`() {
        runBlocking {
            cache.add(InterstitialAdFake())
            delay(delayMillis)

            val retrievedAd = cache.getAndRemove()
            Assertions.assertNull(retrievedAd)
        }
    }

}