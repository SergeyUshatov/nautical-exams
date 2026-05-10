package com.sergius.admob.data.rewarded

import com.google.android.gms.ads.OnUserEarnedRewardListener
import com.google.android.gms.ads.rewarded.RewardItem
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import timber.log.Timber

private const val TAG = "RewardedAdEarnedRewardListener"
class RewardedAdEarnedRewardListener(
    private val appSettings: AppSettings,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher),
): OnUserEarnedRewardListener {
    override fun onUserEarnedReward(p0: RewardItem) {
        coroutineScope.launch(dispatcher) {
            Timber.i("$TAG - User earned the reward.")
            appSettings.saveLastAdShownTime()
            appSettings.setIsFreemium(true)
            appSettings.setPremiumUser(false)
        }
    }
}