package com.sergius.nautical.exams

import android.app.Activity
import androidx.lifecycle.ViewModel
import com.google.android.gms.ads.MobileAds
import com.sergius.admob.data.AdMobManager
import com.sergius.auth.domain.AuthRepository
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.exam.data.BuildConfig
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import timber.log.Timber
import kotlin.time.ExperimentalTime

private const val TAG = "MainViewModel"

class MainViewModel(
    private val authRepository: AuthRepository,
    private val appSettings: AppSettings,
    private val admobManager: AdMobManager,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher),
) : ViewModel() {
    fun isLoggedIn(): Boolean {
        return authRepository.isLoggedIn()
    }

    @OptIn(ExperimentalTime::class)
    fun initAds(activity: Activity) {
        MobileAds.initialize(activity) {
            Timber.d("$TAG - onCreate: initAds")
            admobManager.preLoadInterstitialAds(activity)
            coroutineScope.launch(dispatcher) {
                appSettings.saveLastAdShownTime()
                appSettings.saveAdCooldownPeriod(BuildConfig.AD_COOLDOWN_PERIOD)
            }
        }
    }

}