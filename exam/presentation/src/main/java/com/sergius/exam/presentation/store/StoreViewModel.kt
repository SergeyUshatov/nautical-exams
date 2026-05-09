package com.sergius.exam.presentation.store

import android.app.Activity
import androidx.lifecycle.ViewModel
import com.sergius.billing.data.BillingClientWrapper
import com.sergius.billing.data.model.ProductInfo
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
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.format.char
import kotlinx.datetime.format.optional
import kotlinx.datetime.plus
import kotlin.time.Instant


class StoreViewModel(
    private val billingClient: BillingClientWrapper,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher),
) : ViewModel() {

    private val _state = MutableStateFlow(StoreState())
    val state = _state
        .onStart {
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

    private fun queryActivePurchases() {
        val productIds = SubscriptionEnum.subscriptionIds()
        coroutineScope.launch {
            billingClient.queryActivePurchases()
                .find { purchase ->
                    purchase.products.any { productId -> productId in productIds }
                }?.let { purchase ->
                    val subscriptionStartDate = Instant.fromEpochMilliseconds(purchase.purchaseTime)
                    val productId = purchase.products.first()
                    val timeZone = TimeZone.currentSystemDefault()
                    val subscriptionEndTime = when (productId) {
                        SubscriptionEnum.PRO_1_MONTH.id -> {
                            subscriptionStartDate.plus(1, DateTimeUnit.MONTH, timeZone)
                        }

                        SubscriptionEnum.PRO_3_MONTHS.id -> {
                            subscriptionStartDate.plus(3, DateTimeUnit.MONTH, timeZone)
                        }

                        else -> {
                            subscriptionStartDate
                        }
                    }

                    val customFormat = DateTimeComponents.Format {
                        date(LocalDate.Formats.ISO)
                    }
                    val purchaseStartTime = subscriptionStartDate.format(customFormat)
                    val purchaseEndTime = subscriptionEndTime.format(customFormat)
                    _state.update {
                        it.copy(
                            isPremiumUser = true,
                            purchaseStartTime = purchaseStartTime,
                            purchaseEndTime = purchaseEndTime,
                        )
                    }
                }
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
        coroutineScope.launch {
            billingClient.launchPurchaseFlow(activity = activity, productInfo = product)
        }
    }
}