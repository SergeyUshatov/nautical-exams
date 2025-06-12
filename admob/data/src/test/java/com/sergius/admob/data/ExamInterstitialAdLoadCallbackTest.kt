package com.sergius.admob.data

import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.sergius.core.domain.AppSettings
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import timber.log.Timber

class ExamInterstitialAdLoadCallbackTest {

    private lateinit var appSettings: AppSettings
    private lateinit var adsDeque: InterstitialAdsCache
    private lateinit var ad: InterstitialAd
    private lateinit var timber: Timber.Tree
    private lateinit var callback: ExamInterstitialAdLoadCallback

    @BeforeEach
    fun setup() {
        appSettings = mockk(relaxed = true)
        adsDeque = mockk<InterstitialAdsCache>(relaxed = true)
        ad = mockk<InterstitialAd>(relaxed = true)
        timber = mockk<Timber.Tree>(relaxed = true)
        Timber.plant(timber)

        callback = ExamInterstitialAdLoadCallback(appSettings = appSettings, deque = adsDeque)
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `test onAdLoaded adds ad to queue and sets callback`() {
        callback.onAdLoaded(ad)

        verify { adsDeque.add(ad) }
        verify { ad.fullScreenContentCallback = any<ExamsInterstitialFullScreenContentCallback>() }
        verify { timber.i("ExamInterstitialAdLoadCallback: Interstitial ad loaded successfully.") }
    }

    @Test
    fun `test onAdFailedToLoad logs error message`() {
        val error = mockk<LoadAdError> {
            every { code } returns 123
            every { message } returns "Mock error message"
        }

        callback.onAdFailedToLoad(error)

        verify { timber.i("ExamInterstitialAdLoadCallback: Interstitial ad failed to load ad: 123 - Mock error message") }
    }
}