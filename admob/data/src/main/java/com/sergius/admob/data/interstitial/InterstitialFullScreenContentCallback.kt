package com.sergius.admob.data.interstitial

import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.FullScreenContentCallback
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import timber.log.Timber

private const val TAG = "InterstitialFullScreenContentCallback"

class InterstitialFullScreenContentCallback(
    private val appSettings: AppSettings,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher),
) : FullScreenContentCallback() {
    override fun onAdDismissedFullScreenContent() {
        coroutineScope.launch(dispatcher) {
            appSettings.saveLastAdShownTime()
        }
        Timber.i("$TAG: Interstitial Ad was dismissed.")
    }

    override fun onAdFailedToShowFullScreenContent(adError: AdError) {
        Timber.i("$TAG: Interstitial Ad failed to show.")
    }

    override fun onAdShowedFullScreenContent() {
        coroutineScope.launch(dispatcher) {
            appSettings.saveLastAdShownTime()
        }
        Timber.i("$TAG: Interstitial Ad showed fullscreen content.")
    }

    override fun onAdImpression() {
        coroutineScope.launch(dispatcher) {
            appSettings.saveLastAdShownTime()
        }
        Timber.i("$TAG: Interstitial Ad recorded an impression.")
    }

    override fun onAdClicked() {
        coroutineScope.launch(dispatcher) {
            appSettings.saveLastAdShownTime()
        }
        Timber.i("$TAG: Interstitial Ad was clicked.")
    }
}