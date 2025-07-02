package com.sergius.admob.data

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.google.android.gms.ads.AdView
import timber.log.Timber

class ExamBannerLifecycleEventObserver(private val adView: AdView): LifecycleEventObserver {
    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        when (event) {
            Lifecycle.Event.ON_CREATE -> {
                Timber.i("AdView created")
            }
            Lifecycle.Event.ON_RESUME -> {
                adView.resume()
                // Load ad here if you want to reload on resume (e.g., if navigating back to screen)
                // adView.loadAd(AdRequest.Builder().build())
                Timber.i("AdView resumed")
            }
            Lifecycle.Event.ON_PAUSE -> {
                adView.pause()
                Timber.i("AdView paused")
            }
            Lifecycle.Event.ON_DESTROY -> {
                adView.destroy()
                Timber.i("AdView destroyed")
            }
            else -> { /* Do nothing */ }
        }
    }
}