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

class StoreViewModel(
    private val billingClient: BillingClientWrapper,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher),
) : ViewModel() {

    private val _state = MutableStateFlow(StoreState())
    val state = _state
        .onStart {
            billingClient.startConnection()
            queryProducts()
        }
        .stateIn(
            scope = coroutineScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StoreState(subscriptionsDataState = SubscriptionsDataState.Loading)
        )

    private val _isPremiumUser = MutableStateFlow(false)
    val isPremiumUser = _isPremiumUser
        .onStart {
            queryActivePurchases()
        }
        .stateIn(
            scope = coroutineScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    fun queryActivePurchases() {
        val productIds = SubscriptionEnum.subscriptionIds()
        coroutineScope.launch {
            val isPremium = billingClient.queryActivePurchases()
                .any { purchase ->
                    purchase.products.any { productId -> productId in productIds }
                }
            _isPremiumUser.update {
                isPremium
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