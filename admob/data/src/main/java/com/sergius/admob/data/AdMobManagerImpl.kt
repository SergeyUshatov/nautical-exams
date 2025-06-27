package com.sergius.admob.data

import android.Manifest
import android.app.Activity
import android.content.Context
import androidx.annotation.RequiresPermission
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import timber.log.Timber
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

//todo consider using real ad unit IDs in production
private const val adaptiveTestBannerId = "ca-app-pub-3940256099942544/9214589741"
private const val InterstitialTestAdId = "ca-app-pub-3940256099942544/1033173712"

class AdMobManagerImpl(
    private val appSettings: AppSettings,
    private val bannerLoadListener: AdListener,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher),
) : AdMobManager {
    private lateinit var adaptiveBanner: AdView
    private val interstitialAdsCache = InterstitialAdsCache(maxSize = 4)

    @RequiresPermission(Manifest.permission.INTERNET)
    override fun getAdaptiveBanner(context: Context): AdView {
        if (!::adaptiveBanner.isInitialized) {
            adaptiveBanner = AdView(context).apply {
                setAdSize(AdSize.FULL_BANNER)
                this.adUnitId = adaptiveTestBannerId
                val adRequest = AdRequest.Builder().build()
                loadAd(adRequest)
                this.adListener = bannerLoadListener
            }
        }

        return adaptiveBanner
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun shouldShowInterstitialAd(): Boolean {
        return coroutineScope.async(dispatcher) {
            val lastAdShownTime = appSettings.getLastAdShownTime()
            val cooldown = appSettings.getAdCooldownPeriod()
            val now = Clock.System.now()
            val timePassed = now.minus(lastAdShownTime).inWholeMilliseconds
            timePassed >= cooldown
        }.await()
    }

    override fun showInterstitialAd(context: Context) {
        preLoadInterstitialAds(context)
        coroutineScope.launch(dispatcher) {
            if (shouldShowInterstitialAd()) {
                coroutineScope.launch(Dispatchers.Main) {
                    showInterstitialAdFromCache(context as Activity)
                }
            }
        }
    }

    override fun preLoadInterstitialAds(context: Context) {
        Timber.i("PreLoading interstitial to cache, ads in cache: ${interstitialAdsCache.size()}")
        if (interstitialAdsCache.shouldPreLoadInterstitialAds()) {
            repeat(interstitialAdsCache.maxSize - interstitialAdsCache.size()) {
                loadInterstitialAd(context = context)
            }
        }
    }

    private fun loadInterstitialAd(context: Context) {
        InterstitialAd.load(
            context,
            InterstitialTestAdId,
            AdRequest.Builder().build(),
            ExamInterstitialAdLoadCallback(appSettings = appSettings, deque = interstitialAdsCache),
        )
    }

    private fun showInterstitialAdFromCache(context: Activity) {
        if (interstitialAdsCache.isEmpty()) {
            Timber.e("No interstitial ads available")
            preLoadInterstitialAds(context)
        } else {
            Timber.i("Retrieving interstitial ad from cache")
            interstitialAdsCache.getAndRemove()?.show(context)
            preLoadInterstitialAds(context)
        }
    }
}