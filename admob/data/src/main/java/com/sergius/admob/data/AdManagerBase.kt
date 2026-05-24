package com.sergius.admob.data

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.identifier.AdvertisingIdClient
import com.sergius.nautical.exams.admob.data.BuildConfig
import com.sergius.nautical.exams.admob.data.R
import timber.log.Timber
import java.util.concurrent.atomic.AtomicBoolean

private const val TAG = "AdManagerBase"
abstract class AdManagerBase: IAdManager {
    protected val isMobileAdsInitializeCalled = AtomicBoolean(false)
    private lateinit var googleMobileAdsConsentManager: GoogleMobileAdsConsentManager

    protected abstract fun initializeMobileAdsSdk(context: Context, adId: String)

    override fun initialize(context: Context, adId: String) {
        Timber.d(context.getString(R.string.google_mobile_ads_sdk_version), MobileAds.getVersion())
        googleMobileAdsConsentManager = GoogleMobileAdsConsentManager.getInstance(context)
        googleMobileAdsConsentManager.gatherConsent(activity = context as Activity) { consentError ->
            if (consentError != null) {
                Timber.w("$TAG - ${consentError.errorCode}: ${consentError.message}")
            }

            if (googleMobileAdsConsentManager.canRequestAds) {
                initializeMobileAdsSdk(context = context, adId = adId)
            }
            if (googleMobileAdsConsentManager.isPrivacyOptionsRequired) {
                // Regenerate the options menu to include a privacy setting.
                context.invalidateOptionsMenu()
            }
        }

        if (googleMobileAdsConsentManager.canRequestAds) {
            initializeMobileAdsSdk(context = context, adId = adId)
        }
    }

    protected fun setTestDeviceId(context: Context) {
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
}