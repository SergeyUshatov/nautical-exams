package com.sergius.exam.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import com.google.android.gms.ads.OnUserEarnedRewardListener
import com.sergius.admob.data.IAdManager
import com.sergius.admob.data.nextDelay
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

abstract class ExamViewModel(
    protected val examRepository: ExamRepository,
    protected val appSettings: AppSettings,
    protected val adMobManager: IAdManager,
    protected val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    protected val coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher)
) : ViewModel() {

    fun wait(timeToWait: Long = 1000, postWait: () -> Unit) {
        coroutineScope.launch(dispatcher) {
            delay(timeToWait)
            postWait()
        }
    }

    fun loadAndShowAd(context: Context, adId: String) {
        coroutineScope.launch(dispatcher) {
            delay(Random.nextDelay())
            if (!appSettings.isPremiumUser()) {
                adMobManager.showAd(context, adId = adId)
            }
        }
    }

    fun incrementAppEngagement() {
        coroutineScope.launch(dispatcher) {
            if (!appSettings.isPremiumUser()) {
                appSettings.incrementAppEngagementScore()
            }
        }
    }

    fun incrementAdOpportunity() {
        coroutineScope.launch(dispatcher) {
            if (!appSettings.isPremiumUser()) {
                appSettings.incrementAdOpportunityCount()
            }
        }
    }
}