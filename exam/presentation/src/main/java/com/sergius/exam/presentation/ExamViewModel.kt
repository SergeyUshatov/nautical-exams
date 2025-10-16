package com.sergius.exam.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import com.sergius.admob.data.IInterstitialAdManager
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
    protected val adMobManager: IInterstitialAdManager,
    protected val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    protected val coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher)
) : ViewModel() {

    fun wait(timeToWait: Long = 1000, postWait: () -> Unit) {
        coroutineScope.launch(dispatcher) {
            delay(timeToWait)
            postWait()
        }
    }

    fun loadAndShowInterstitialAd(context: Context, interstitialAdId: String) {
        coroutineScope.launch(dispatcher) {
            delay(Random.nextDelay())
            adMobManager.showInterstitialAd(context, interstitialAdId = interstitialAdId)
        }
    }

    fun incrementAppEngagement() {
        coroutineScope.launch(dispatcher) {
            appSettings.incrementAppEngagementScore()
        }
    }

    fun incrementAdOpportunity() {
        coroutineScope.launch(dispatcher) {
            appSettings.incrementAdOpportunityCount()
        }
    }
}