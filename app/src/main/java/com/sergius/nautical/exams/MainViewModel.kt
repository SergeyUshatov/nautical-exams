package com.sergius.nautical.exams

import android.app.Activity
import androidx.lifecycle.ViewModel
import com.google.android.gms.ads.OnUserEarnedRewardListener
import com.sergius.admob.data.IAdManager
import com.sergius.auth.domain.AuthRepository
import com.sergius.billing.data.BillingClientWrapper
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.exam.presentation.R
import com.sergius.exam.presentation.store.SubscriptionEnum
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class MainViewModel(
    private val authRepository: AuthRepository,
    private val admobManager: IAdManager,
    private val rewardListener: OnUserEarnedRewardListener,
    private val billingClient: BillingClientWrapper,
    private val appSettings: AppSettings,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher)
) : ViewModel() {
    private val _activePurchases = billingClient.activePurchases
    private val _state = MutableStateFlow(MainState())
    val state = _state
        .onStart {
            val loggedIn = isLoggedIn()
            val premiumUser = appSettings.isPremiumUser()
            _state.update {
                it.copy(
                    isLoggedIn = loggedIn,
                    isPremiumUser = premiumUser
                )
            }

            if (loggedIn) {
                billingClient.queryActivePurchases()
                _activePurchases.collect { purchases ->
                    val productIds = SubscriptionEnum.subscriptionIds()
                    val activeSubscription = purchases.find { purchase ->
                        purchase.products.any { it in productIds }
                    }
                    if (activeSubscription == null) {
                        appSettings.setPremiumUser(false)
                        appSettings.setPremiumPurchaseDate(null)
                        appSettings.setSubscriptionEndDate(null)

                        _state.update {
                            it.copy(
                                isPremiumUser = false,
                                purchaseDate = null,
                                subscriptionEndDate = null
                            )
                        }
                    } else {
                        val subscriptionStartDate = Instant.fromEpochMilliseconds(activeSubscription.purchaseTime)
                        val productId = activeSubscription.products.first()
                        val timeZone = TimeZone.currentSystemDefault()

                        val subscriptionEndTime = when (productId) {
                            SubscriptionEnum.PRO_1_MONTH.id -> subscriptionStartDate.plus(1, DateTimeUnit.MONTH, timeZone)
                            SubscriptionEnum.PRO_3_MONTHS.id -> subscriptionStartDate.plus(3, DateTimeUnit.MONTH, timeZone)
                            else -> subscriptionStartDate
                        }
                        val isPremium = true
                        val purchaseDate = subscriptionStartDate.toEpochMilliseconds()
                        val subscriptionEndDate = subscriptionEndTime.toEpochMilliseconds()
                        appSettings.setPremiumUser(isPremium)
                        appSettings.setPremiumPurchaseDate(purchaseDate)
                        appSettings.setSubscriptionEndDate(subscriptionEndDate)
                        _state.update {
                            it.copy(
                                isPremiumUser = isPremium,
                                purchaseDate = purchaseDate,
                                subscriptionEndDate = subscriptionEndDate
                            )
                        }
                    }
                }
            }

        }
        .stateIn(
            scope = coroutineScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MainState()
        )

    private fun isLoggedIn(): Boolean {
        return authRepository.isLoggedIn()
    }

    @OptIn(ExperimentalTime::class)
    fun initAds(activity: Activity) {
        coroutineScope.launch {
            if (!appSettings.isPremiumUser()) {
                admobManager.initialize(
                    context = activity,
                    adId = activity.resources.getString(R.string.rewarded_test_ad_id)
                )
            }
        }
    }

    fun clearAdListener() {
        admobManager.clearListener()
    }

    fun setAdListener() {
        admobManager.setListener(listener = rewardListener)
    }

}