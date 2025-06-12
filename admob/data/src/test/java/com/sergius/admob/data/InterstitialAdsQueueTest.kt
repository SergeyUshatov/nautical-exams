package com.sergius.admob.data

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import org.junit.jupiter.api.assertNull
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class InterstitialAdsQueueTest {

    private lateinit var cache: InterstitialAdsCache

    @BeforeEach
    fun setUp() {
        cache = InterstitialAdsCache(maxSize = 5)
    }

    @Test
    fun `test queue is empty when initialized`() {
        assertTrue(cache.isEmpty())
    }

    @Test
    fun `test size returns correct number of ads`() {
        val ad1 = InterstitialAdFake()
        val ad2 = InterstitialAdFake()

        cache.add(ad1)
        cache.add(ad2)

        assertEquals(2, cache.size())
    }

    @Test
    fun `test add ad to the queue`() {
        val ad = InterstitialAdFake()
        cache.add(ad)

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
    fun `test queue max size`() {
        repeat(cache.maxSize + 1) {
            val ad = InterstitialAdFake()
            cache.add(ad)
        }

        repeat(cache.maxSize) {
            val retrievedAd = cache.getAndRemove()
            assertNotNull(retrievedAd)
        }

        val retrievedAd = cache.getAndRemove()
        assertNull(retrievedAd)
        assertTrue(cache.isEmpty())
    }

    @Test
    fun `test shouldPreLoadInterstitialAds returns true when cache is empty`() {
        Assertions.assertTrue(cache.shouldPreLoadInterstitialAds())
    }

    @Test
    fun `test shouldPreLoadInterstitialAds returns true when cache size is less than half of maxSize`() {
        val ad = InterstitialAdFake()
        cache.add(ad) // Add one ad, size is now 1

        Assertions.assertTrue(cache.shouldPreLoadInterstitialAds())
    }

    @Test
    fun `test shouldPreLoadInterstitialAds returns false when cache size is greater than or equal to half of maxSize`() {
        val ad = InterstitialAdFake()
        repeat(cache.threshold) {
            cache.add(ad)
        }

        Assertions.assertFalse(cache.shouldPreLoadInterstitialAds())
    }

}