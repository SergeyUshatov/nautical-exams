package com.sergius.exam.presentation.store

import android.app.Activity
import androidx.lifecycle.ViewModel
import com.android.billingclient.api.Purchase
import com.sergius.billing.data.BillingClientWrapper
import com.sergius.billing.data.model.ProductInfo
import com.sergius.billing.data.model.PurchaseState
import com.sergius.billing.data.model.SubscriptionsDataState
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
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
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.plus
import timber.log.Timber
import kotlin.time.Instant


class StoreViewModel(
    private val billingClient: BillingClientWrapper,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher),
) : ViewModel() {
    private val _purchaseState = billingClient.purchaseState
    private val _activePurchases = billingClient.activePurchases

    private val _state = MutableStateFlow(StoreState())
    val state = _state
        .onStart {
            coroutineScope.launch {
                _purchaseState.collect { purchaseResult ->
                    handlePurchaseResult(purchaseResult)
                }
            }

            coroutineScope.launch {
                _activePurchases.collect { purchases ->
                    updatePremiumStatusFromPurchases(purchases)
                }
            }
            billingClient.startConnection()
            queryActivePurchases()
            queryProducts()
        }
        .stateIn(
            scope = coroutineScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StoreState(
                subscriptionsDataState = SubscriptionsDataState.Loading,
                isPremiumUser = false,
            )
        )

    private fun handlePurchaseResult(result: PurchaseState) {
        when (result) {
            is PurchaseState.Success -> {
                Timber.i("Payment Success! Updating UI...")
                _state.update {
                    it.copy(isPremiumUser = true)
                }
            }

            is PurchaseState.Error -> {
                Timber.e("Payment Error: ${result.message}")
            }

            is PurchaseState.UserCanceled -> {
                Timber.i("User canceled the flow")
            }

            is PurchaseState.Pending -> {
                Timber.i("Purchase is pending...")
            }
        }
    }

    private fun updatePremiumStatusFromPurchases(purchases: List<Purchase>) {
        val productIds = SubscriptionEnum.subscriptionIds()

        val activeSubscription = purchases.find { purchase ->
            purchase.products.any { it in productIds }
        }

        if (activeSubscription != null) {
            val subscriptionStartDate = Instant.fromEpochMilliseconds(activeSubscription.purchaseTime)
            val productId = activeSubscription.products.first()
            val timeZone = TimeZone.currentSystemDefault()

            val subscriptionEndTime = when (productId) {
                SubscriptionEnum.PRO_1_MONTH.id -> subscriptionStartDate.plus(1, DateTimeUnit.MONTH, timeZone)
                SubscriptionEnum.PRO_3_MONTHS.id -> subscriptionStartDate.plus(3, DateTimeUnit.MONTH, timeZone)
                else -> subscriptionStartDate
            }

            val customFormat = DateTimeComponents.Format { date(LocalDate.Formats.ISO) }

            _state.update {
                it.copy(
                    isPremiumUser = true,
                    purchaseStartTime = subscriptionStartDate.format(customFormat),
                    purchaseEndTime = subscriptionEndTime.format(customFormat)
                )
            }
        } else {
            _state.update {
                it.copy(
                    isPremiumUser = false,
                    purchaseStartTime = null,
                    purchaseEndTime = null
                )
            }
        }
    }

    private fun queryActivePurchases() {
        coroutineScope.launch {
            billingClient.queryActivePurchases()
        }
    }

    fun queryProducts() {
        val productIds = SubscriptionEnum.subscriptionIds()
        coroutineScope.launch {
            val products = billingClient.queryProducts(productIds = productIds)
            _state.update {
                it.copy(
                    subscriptionsDataState = if (products.isEmpty()) {
                        SubscriptionsDataState.Error(message = "No products found")
                    } else {
                        SubscriptionsDataState.Success(products)
                    },
                )
            }
        }
    }

    fun subscribe(activity: Activity, product: ProductInfo) {
        billingClient.launchPurchaseFlow(activity = activity, productInfo = product)
    }
}