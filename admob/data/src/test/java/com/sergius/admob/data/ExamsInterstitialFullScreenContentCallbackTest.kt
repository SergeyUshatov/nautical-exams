package com.sergius.admob.data

import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.sergius.admob.data.interstitial.InterstitialFullScreenContentCallback
import com.sergius.core.domain.AppSettings
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import timber.log.Timber

class ExamsInterstitialFullScreenContentCallbackTest {
    private lateinit var mockInterstitialAd: InterstitialAd
    private lateinit var mockTimber: Timber.Tree
    private lateinit var callback: InterstitialFullScreenContentCallback
    private lateinit var appSettings: AppSettings

    @BeforeEach
    fun setUp() {
        appSettings = mockk(relaxed = true)
        mockInterstitialAd = mockk(relaxed = true)
        mockTimber = mockk(relaxed = true)
        Timber.plant(mockTimber)
        callback = InterstitialFullScreenContentCallback(appSettings = appSettings)
    }

    @Test
    fun `test onAdDismissedFullScreenContent sets interstitialAd to null and logs message`() {
        callback.onAdDismissedFullScreenContent()
        verify("Interstitial Ad was dismissed.")
    }

    @Test
    fun `test onAdFailedToShowFullScreenContent sets interstitialAd to null and logs message`() {
        val mockAdError = mockk<AdError>(relaxed = true)
        callback.onAdFailedToShowFullScreenContent(mockAdError)
        verify { mockTimber.i("Interstitial Ad failed to show.") }
    }

    @Test
    fun `test onAdShowedFullScreenContent logs message`() {
        callback.onAdShowedFullScreenContent()
        verify("Interstitial Ad showed fullscreen content.")
    }

    @Test
    fun `test onAdImpression logs message`() {
        callback.onAdImpression()
        verify("Interstitial Ad recorded an impression.")
    }

    @Test
    fun `test onAdClicked logs message`() {
        callback.onAdClicked()
        verify("Interstitial Ad was clicked.")
    }

    private fun verify(message: String) {
        coVerify { appSettings.saveLastAdShownTime() }
        verify { mockTimber.i(message) }
    }
}