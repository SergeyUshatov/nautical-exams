package com.sergius.admob.data.interstitial

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.OnUserEarnedRewardListener
import com.google.android.gms.ads.admanager.AdManagerAdRequest
import com.google.android.gms.ads.admanager.AdManagerInterstitialAd
import com.google.android.gms.ads.admanager.AdManagerInterstitialAdLoadCallback
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.sergius.admob.data.AdCache
import com.sergius.admob.data.AdManagerBase
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.nautical.exams.admob.data.BuildConfig
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

private const val TAG = "InterstitialAdManager"

class InterstitialAdManager(
    private val appSettings: AppSettings,
    private val adsCache: AdCache<InterstitialAd>,
    private val adLoadCallback: AdManagerInterstitialAdLoadCallback,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher),
) : AdManagerBase() {

    override fun setListener(listener: OnUserEarnedRewardListener) {
        // No listener to set for interstitial ads, but method must be implemented
    }

    override fun clearListener() {
         // No listener to clear for interstitial ads, but method must be implemented
    }

    override fun initializeMobileAdsSdk(context: Context, adId: String) {
        if (isMobileAdsInitializeCalled.getAndSet(true)) {
            return
        }

        Timber.i("Initializing Mobile Ads SDK")
        coroutineScope.launch(dispatcher) {
            setTestDeviceId(context)
            MobileAds.initialize(context) {}

            appSettings.saveLastAdShownTime()
            appSettings.saveAdCooldownPeriod(BuildConfig.AD_COOLDOWN_PERIOD)
            appSettings.saveAppMinEngagementScore(BuildConfig.APP_MIN_ENGAGEMENT_SCORE)
            appSettings.resetAppEngagementScore()
            appSettings.resetAdOpportunityCount()

            preLoadAds(context = context, adId = adId)
        }
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun shouldShowAd(): Boolean {
        return coroutineScope.async(dispatcher) {
            val lastAdShownTime = appSettings.getLastAdShownTime()
            val cooldown = appSettings.getAdCooldownPeriod()
            val timePassed = Clock.System.now().minus(lastAdShownTime).inWholeMilliseconds

            if (timePassed < cooldown) {
                Timber.d("AdStrategy, Ad on cooldown. Time remaining: ${cooldown - timePassed}ms")
                return@async false
            }

            val adOpportunityCount = appSettings.getAdOpportunityCount()
            val adOpportunityThreshold = appSettings.getAdOpportunityThreshold()
            if (adOpportunityCount < adOpportunityThreshold) {
                Timber.d("AdStrategy, Not enough ad opportunities. Current: $adOpportunityCount, Threshold: $adOpportunityThreshold")
                return@async false
            }

            val appEngagementScore = appSettings.getAppEngagementScore()
            val appMinEngagementScore = appSettings.getAppMinEngagementScore()
            if (appEngagementScore < appMinEngagementScore) {
                Timber.d("AdStrategy, Low app engagement score. Current: $appEngagementScore, Min: $appMinEngagementScore")
                return@async false
            }

            Timber.d("AdStrategy, All conditions met for showing interstitial ad")
            true
        }.await()
    }

    override fun showAd(context: Context, adId: String) {
        preLoadAds(context, adId)
        coroutineScope.launch(dispatcher) {
            try {
                if (shouldShowAd()) {
                    (context as Activity).runOnUiThread {
                        showAdFromCache(context, interstitialAdId = adId)
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error occurred while showing interstitial ad.")
            }
        }
    }

    override fun preLoadAds(context: Context, adId: String) {
        Timber.i("PreLoading interstitial to cache, ads in cache: ${adsCache.size()}")
        coroutineScope.launch(dispatcher) {
            try {
                if (adsCache.shouldPreLoadAds()) {
                    repeat(adsCache.maxSize() - adsCache.size()) {
                        loadInterstitialAd(context = context, interstitialAdId = adId)
                        delay(2000)
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error occurred while pre loading interstitial ad.")
            }
        }
    }

    private fun loadInterstitialAd(context: Context, interstitialAdId: String) {
        try {
            (context as Activity).runOnUiThread {
                AdManagerInterstitialAd.load(
                    context,
                    interstitialAdId,
                    AdManagerAdRequest.Builder().build(),
                    adLoadCallback
                )
            }
        } catch (e: Exception) {
            Timber.e(e, "Error occurred while loading interstitial ad.")
        }
    }

    private fun showAdFromCache(context: Activity, interstitialAdId: String) {
        if (adsCache.isEmpty()) {
            Timber.i("No interstitial ads available")
            preLoadAds(context, adId = interstitialAdId)
        } else {
            Timber.i("Retrieving interstitial ad from cache")
            adsCache.getAndRemove()?.show(context)
            preLoadAds(context, adId = interstitialAdId)
        }
    }
}