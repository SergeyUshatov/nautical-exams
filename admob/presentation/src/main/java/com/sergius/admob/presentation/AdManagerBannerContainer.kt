package com.sergius.admob.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.admanager.AdManagerAdRequest
import com.google.android.gms.ads.admanager.AdManagerAdView
import com.sergius.nautical.exams.admob.presentation.R
import timber.log.Timber

private const val TAG = "BannerAdListener"
@Composable
fun AdManagerBannerContainer(
  adUnitId: String,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val adView = remember { AdManagerAdView(context) }
  adView.adUnitId = adUnitId
  adView.setAdSize(AdSize.FULL_BANNER)

  AdManagerBannerAd(adView, modifier)
  adView.adListener = object : AdListener() {
    override fun onAdLoaded() {
      Timber.i(context.getString(R.string.banner_ad_loaded_successfully, TAG))
    }

    override fun onAdClosed() {
      Timber.i(context.getString(R.string.banner_ad_closed, TAG))
    }

    override fun onAdOpened() {
      Timber.i(context.getString(R.string.banner_ad_opened, TAG))
    }

    override fun onAdClicked() {
      Timber.i(context.getString(R.string.banner_ad_clicked, TAG))
    }

    override fun onAdFailedToLoad(error: LoadAdError) {
      Timber.i(context.getString(R.string.banner_failed_to_load_ad, TAG, error.code, error.message))
    }

    override fun onAdImpression() {
      Timber.i(context.getString(R.string.banner_impression_recorded, TAG))
    }
  }

  // Prevent loading the AdView if the app is in preview mode.
  if (!LocalInspectionMode.current) {
    adView.loadAd(AdManagerAdRequest.Builder().build())
  }

  DisposableEffect(Unit) {
    onDispose {
      adView.destroy()
    }
  }
}
