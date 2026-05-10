package com.sergius.admob.data.rewarded

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.OnUserEarnedRewardListener
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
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

private const val TAG = "RewardedAdManager"

class RewardedAdManager(
    private val appSettings: AppSettings,
    private val adsCache: AdCache<RewardedAd>,
    private val adLoadCallback: RewardedAdLoadCallback,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher),
) : AdManagerBase() {

    // Instead of a constructor param, make it nullable and settable
    private var rewardListener: OnUserEarnedRewardListener? = null

    override fun setListener(listener: OnUserEarnedRewardListener) {
        this.rewardListener = listener
    }

    override fun clearListener() {
        this.rewardListener = null
    }

    override fun initializeMobileAdsSdk(context: Context, adId: String) {
        coroutineScope.launch(dispatcher) {
            if (isMobileAdsInitializeCalled.getAndSet(true)) {
                return@launch
            }
            Timber.i("Initializing Mobile Ads SDK")
            setTestDeviceId(context)
            MobileAds.initialize(context) {}

            appSettings.saveLastAdShownTime()
            appSettings.saveAdCooldownPeriod(BuildConfig.AD_COOLDOWN_PERIOD)

            preLoadAds(context = context, adId = adId)
        }
    }

    override fun preLoadAds(context: Context, adId: String) {
        Timber.i("PreLoading Rewarded to cache, ads in cache: ${adsCache.size()}")
        coroutineScope.launch(dispatcher) {
            try {
                if (adsCache.shouldPreLoadAds()) {
                    repeat(adsCache.maxSize() - adsCache.size()) {
                        loadRewardedAd(context = context, adId = adId)
                        delay(2000)
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error occurred while pre loading Rewarded ad.")
            }
        }
    }

    private fun loadRewardedAd(context: Context, adId: String) {
        try {
            (context as Activity).runOnUiThread {
                RewardedAd.load(
                    context.applicationContext,
                    adId,
                    AdRequest.Builder().build(),
                    adLoadCallback
                )
            }
        } catch (e: Exception) {
            Timber.e(e, "Error occurred while loading Rewarded ad.")
        }
    }

    override suspend fun shouldShowAd(): Boolean {
        return coroutineScope.async(dispatcher) {
            val lastAdShownTime = appSettings.getLastAdShownTime()
            val cooldown = appSettings.getAdCooldownPeriod()
            val timePassed = Clock.System.now().minus(lastAdShownTime).inWholeMilliseconds

            if (timePassed < cooldown) {
                Timber.d("AdStrategy, Ad on cooldown. Time remaining: ${cooldown - timePassed}ms")
                return@async false
            }

            Timber.d("AdStrategy, All conditions met for showing Rewarded ad")
            true
        }.await()
    }

    override fun showAd(context: Context, adId: String) {
        coroutineScope.launch(dispatcher) {
            try {
                if (shouldShowAd()) {
                    showAdFromCache(
                        context = context as Activity,
                        adId = adId,
                        rewardListener = rewardListener
                    )
                }
            } catch (e: Exception) {
                Timber.e(e, "Error occurred while showing Rewarded ad.")
            }
        }
    }

    private fun showAdFromCache(context: Activity, adId: String, rewardListener: OnUserEarnedRewardListener?) {
        if (adsCache.isEmpty()) {
            Timber.i("No Rewarded ads available")
            preLoadAds(context, adId = adId)
        } else {
            rewardListener?.let {
                Timber.i("Retrieving Rewarded ad from cache")
                val ad: RewardedAd? = adsCache.getAndRemove()
                context.runOnUiThread {
                    ad?.show(context, rewardListener)
                }
            } ?: run {
                Timber.w("RewardListener is null, cannot show Rewarded ad")
                preLoadAds(context, adId = adId)
            }
        }
    }

}