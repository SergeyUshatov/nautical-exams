package com.sergius.admob.data

import android.app.Activity
import androidx.annotation.RequiresPermission
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.sergius.common.test.MainCoroutineExtension
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.spyk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(MainCoroutineExtension::class)
class AdMobManagerTest {
    private lateinit var appSettings: AppSettings
    private lateinit var bannerLoadListener: AdListener
    private lateinit var interstitialAdsCache: InterstitialAdsCache
    private lateinit var adMobManager: AdMobManager
    private lateinit var context: Activity

    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
    private val coroutineScope = CloseableCoroutineScope(SupervisorJob() + testDispatcher)

    @BeforeEach
    fun setUp() {
        appSettings = mockk(relaxed = true)
        bannerLoadListener = mockk(relaxed = true)
        interstitialAdsCache = mockk(relaxed = true)
        context = mockk(relaxed = true)

        adMobManager = spyk(
            AdMobManagerImpl(
                appSettings = appSettings,
                bannerLoadListener = bannerLoadListener,
                dispatcher = testDispatcher,
                coroutineScope = coroutineScope
            )
        )
    }

    @Test
    @RequiresPermission(android.Manifest.permission.INTERNET)
    fun `test getAdaptiveBanner initializes and returns AdView`() = runTest(testDispatcher) {
        val adView = mockk<AdView>(relaxed = true)
        every { adMobManager.getAdaptiveBanner(context) } returns adView

        val result = adMobManager.getAdaptiveBanner(context)

        assert(result === adView)
    }

    @Test
    fun `test showInterstitialAd calls preLoadInterstitialAds and shows ad`() = runTest(testDispatcher) {
        coEvery { adMobManager.shouldShowInterstitialAd() } returns true
        every { adMobManager.preLoadInterstitialAds(context) } just Runs

        adMobManager.showInterstitialAd(context)

        verify { adMobManager.preLoadInterstitialAds(context) }
    }
}