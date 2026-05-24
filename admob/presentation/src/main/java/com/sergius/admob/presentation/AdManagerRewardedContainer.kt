package com.sergius.admob.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import timber.log.Timber

private const val TAG = "AdManagerRewardedContainer"

@Composable
fun AdManagerRewardedContainer(
    adUnitId: String,
    modifier: Modifier = Modifier
) {
    var rewardedAd: RewardedAd? = null
    val context = LocalContext.current
    RewardedAd.load(
        context,
        adUnitId,
        AdRequest.Builder().build(),
        object : RewardedAdLoadCallback() {
            override fun onAdLoaded(ad: RewardedAd) {
                Timber.d( "$TAG - Ad was loaded.")
                rewardedAd = ad
            }

            override fun onAdFailedToLoad(adError: LoadAdError) {
                Timber.d(adError.message, TAG)
                rewardedAd = null
            }
        },
    )
}