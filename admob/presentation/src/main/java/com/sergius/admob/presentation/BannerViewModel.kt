package com.sergius.admob.presentation

import android.annotation.SuppressLint
import android.app.Application
import androidx.lifecycle.ViewModel
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize.FULL_BANNER
import com.google.android.gms.ads.AdView
import com.sergius.admob.data.ExamBannerLifecycleEventObserver

class BannerViewModel(
    private val application: Application,
    private val adListener: AdListener,
) : ViewModel() {

    fun createAdView(adUnitId: String) = AdView(application).apply {
        this.adUnitId = adUnitId
        setAdSize(FULL_BANNER)
    }

    fun createLifecycleEventObserverFor(adView: AdView) = ExamBannerLifecycleEventObserver(adView = adView)

    fun setAdListener(adView: AdView) {
        adView.adListener = adListener
    }

    @SuppressLint("MissingPermission")
    fun loadBannerAd(adView: AdView) {
        adView.loadAd(AdRequest.Builder().build())
    }

}