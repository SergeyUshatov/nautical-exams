package com.sergius.admob.data

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.google.android.gms.ads.AdView
import io.mockk.Called
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class ExamBannerLifecycleEventObserverTest {
    private lateinit var adView: AdView
    private lateinit var observer: ExamBannerLifecycleEventObserver
    private lateinit var lifecycleOwner: LifecycleOwner

    @BeforeEach
    fun setUp() {
        adView = mockk(relaxed = true) // Mock AdView with relaxed behavior
        observer = ExamBannerLifecycleEventObserver(adView)
        lifecycleOwner = mockk(relaxed = true) // Mock LifecycleOwner
    }

    @Test
    fun `test ON_CREATE logs AdView created`() {
        observer.onStateChanged(lifecycleOwner, Lifecycle.Event.ON_CREATE)
        verify { adView wasNot Called } // AdView methods should not be called
    }

    @Test
    fun `test ON_RESUME resumes AdView`() {
        observer.onStateChanged(lifecycleOwner, Lifecycle.Event.ON_RESUME)
        verify { adView.resume() }
    }

    @Test
    fun `test ON_PAUSE pauses AdView`() {
        observer.onStateChanged(lifecycleOwner, Lifecycle.Event.ON_PAUSE)
        verify { adView.pause() }
    }

    @Test
    fun `test ON_DESTROY destroys AdView`() {
        observer.onStateChanged(lifecycleOwner, Lifecycle.Event.ON_DESTROY)
        verify { adView.destroy() }
    }

    @Test
    fun `test other lifecycle events do nothing`() {
        observer.onStateChanged(lifecycleOwner, Lifecycle.Event.ON_START)
        verify { adView wasNot Called }
    }
}