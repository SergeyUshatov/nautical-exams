package com.sergius.admob.data

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.admanager.AdManagerAdRequest
import com.google.android.gms.ads.admanager.AdManagerInterstitialAd
import com.google.android.gms.ads.admanager.AdManagerInterstitialAdLoadCallback
import com.google.android.gms.ads.identifier.AdvertisingIdClient
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.nautical.exams.admob.data.BuildConfig
import com.sergius.nautical.exams.admob.data.R
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

private const val TAG = "InterstitialAdManager"

class InterstitialAdManager(
    private val appSettings: AppSettings,
    private val adsCache: InterstitialAdsCache,
    private val adManagerInterstitialAdLoadCallback: AdManagerInterstitialAdLoadCallback,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher),
) : IInterstitialAdManager {

    private val isMobileAdsInitializeCalled = AtomicBoolean(false)
    private lateinit var googleMobileAdsConsentManager: GoogleMobileAdsConsentManager

    override fun initilize(context: Context, interstitialAdId: String) {
        Timber.d(context.getString(R.string.google_mobile_ads_sdk_version), MobileAds.getVersion())

        googleMobileAdsConsentManager = GoogleMobileAdsConsentManager.getInstance(context)
        googleMobileAdsConsentManager.gatherConsent(activity = context as Activity) { consentError ->
            if (consentError != null) {
                Timber.w("$TAG - ${consentError.errorCode}: ${consentError.message}")
            }

            if (googleMobileAdsConsentManager.canRequestAds) {
                initializeMobileAdsSdk(context = context, interstitialAdId = interstitialAdId)
            }
            if (googleMobileAdsConsentManager.isPrivacyOptionsRequired) {
                // Regenerate the options menu to include a privacy setting.
                context.invalidateOptionsMenu()
            }
        }

        if (googleMobileAdsConsentManager.canRequestAds) {
            initializeMobileAdsSdk(context = context, interstitialAdId = interstitialAdId)
        }
    }

    private fun initializeMobileAdsSdk(context: Context, interstitialAdId: String) {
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

            preLoadInterstitialAds(context = context, interstitialAdId = interstitialAdId)
        }
    }

    private fun setTestDeviceId(context: Context) {
        if (BuildConfig.DEBUG) {
            Timber.d("Debug mode, using test ads")
            try {
                val adIdInfo = AdvertisingIdClient.getAdvertisingIdInfo(context)
                val testDeviceIds = listOf(adIdInfo.id)
                MobileAds.setRequestConfiguration(
                    RequestConfiguration.Builder()
                        .setTestDeviceIds(testDeviceIds)
                        .build()
                )
            } catch (e: Exception) {
                Timber.w("Could not set test device IDs: ${e.message}")
            }
        } else {
            Timber.w("Production mode, using real ads")
        }
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun shouldShowInterstitialAd(): Boolean {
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

    override fun showInterstitialAd(context: Context, interstitialAdId: String) {
        preLoadInterstitialAds(context, interstitialAdId)
        coroutineScope.launch(dispatcher) {
            try {
                if (shouldShowInterstitialAd()) {
                    (context as Activity).runOnUiThread {
                        showInterstitialAdFromCache(context, interstitialAdId = interstitialAdId)
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error occurred while showing interstitial ad.")
            }
        }
    }

    override fun preLoadInterstitialAds(context: Context, interstitialAdId: String) {
        Timber.i("PreLoading interstitial to cache, ads in cache: ${adsCache.size()}")
        coroutineScope.launch(dispatcher) {
            try {
                if (adsCache.shouldPreLoadInterstitialAds()) {
                    repeat(adsCache.maxSize - adsCache.size()) {
                        loadInterstitialAd(context = context, interstitialAdId = interstitialAdId)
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
                    adManagerInterstitialAdLoadCallback
                )
            }
        } catch (e: Exception) {
            Timber.e(e, "Error occurred while loading interstitial ad.")
        }
    }

    private fun showInterstitialAdFromCache(context: Activity, interstitialAdId: String) {
        if (adsCache.isEmpty()) {
            Timber.i("No interstitial ads available")
            preLoadInterstitialAds(context, interstitialAdId = interstitialAdId)
        } else {
            Timber.i("Retrieving interstitial ad from cache")
            adsCache.getAndRemove()?.show(context)
            preLoadInterstitialAds(context, interstitialAdId = interstitialAdId)
        }
    }
}