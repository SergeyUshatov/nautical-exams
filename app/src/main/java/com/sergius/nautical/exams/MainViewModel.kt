package com.sergius.nautical.exams

import android.app.Activity
import androidx.lifecycle.ViewModel
import com.sergius.admob.data.IInterstitialAdManager
import com.sergius.auth.domain.AuthRepository
import com.sergius.exam.presentation.R
import kotlin.time.ExperimentalTime

class MainViewModel(
    private val authRepository: AuthRepository,
    private val admobManager: IInterstitialAdManager,
) : ViewModel() {
    fun isLoggedIn(): Boolean {
        return authRepository.isLoggedIn()
    }

    @OptIn(ExperimentalTime::class)
    fun initAds(activity: Activity) {
        admobManager.initilize(
            context = activity,
            interstitialAdId = activity.resources.getString(R.string.interstitial_test_ad_id)
        )
    }

}