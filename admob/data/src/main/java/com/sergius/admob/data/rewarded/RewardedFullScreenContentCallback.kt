package com.sergius.admob.data.rewarded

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

private const val TAG = "RewardedFullScreenContentCallback"

class RewardedFullScreenContentCallback(
    private val appSettings: AppSettings,
    private val cache: RewardedAdsCache,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher),
): FullScreenContentCallback() {
    override fun onAdFailedToShowFullScreenContent(error: AdError) {
        Timber.i("${TAG}: Rewarded Ad failed to show.")
        cache.evictStaleAds()
    }

    override fun onAdShowedFullScreenContent() {
        Timber.i("${TAG}: Rewarded Ad showed fullscreen content.")
    }

    override fun onAdDismissedFullScreenContent() {
        coroutineScope.launch(dispatcher) {
            cache.evictStaleAds()
        }
        Timber.i("$TAG: Rewarded Ad was dismissed.")
    }

    override fun onAdImpression() {
        Timber.i("${TAG}: Rewarded Ad recorded an impression.")
    }

    override fun onAdClicked() {
        Timber.i("${TAG}: Rewarded Ad was clicked.")
    }
}