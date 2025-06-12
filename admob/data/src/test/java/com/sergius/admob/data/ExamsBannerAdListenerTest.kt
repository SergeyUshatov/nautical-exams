package com.sergius.admob.data

import com.google.android.gms.ads.LoadAdError
import com.sergius.admob.data.ExamsBannerAdListener
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import timber.log.Timber

class ExamsBannerAdListenerTest {
    private lateinit var listener: ExamsBannerAdListener
    private lateinit var timber: Timber.Tree


    @BeforeEach
    fun setup() {
        listener = ExamsBannerAdListener()
        timber = mockk<Timber.Tree>(relaxed = true)
        Timber.plant(timber)
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `test onAdLoaded logs message`() {
        listener.onAdLoaded()
        verify { timber.i("ExamsBannerAdListener: Banner ad loaded successfully.") }
    }

    @Test
    fun `test onAdClosed logs message`() {
        listener.onAdClosed()
        verify { timber.i("ExamsBannerAdListener: Banner ad closed.") }
    }

    @Test
    fun `test onAdOpened logs message`() {
        listener.onAdOpened()
        verify { timber.i("ExamsBannerAdListener: Banner ad opened.") }
    }

    @Test
    fun `test onAdClicked logs message`() {
        listener.onAdClicked()
        verify { timber.i("ExamsBannerAdListener: Banner ad clicked.") }
    }

    @Test
    fun `test onAdFailedToLoad logs error message`() {
        val mockError = mockk<LoadAdError> {
            every { code } returns 123
            every { message } returns "Mock error message"
        }

        listener.onAdFailedToLoad(mockError)
        verify { timber.i("ExamsBannerAdListener: Banner failed to load ad: 123 - Mock error message") }
    }

    @Test
    fun `test onAdImpression logs message`() {
        listener.onAdImpression()
        verify { timber.i("ExamsBannerAdListener: Banner impression recorded.") }
    }
}