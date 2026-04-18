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

// Define your product IDs here. Ideally, these would come from a remote config.
private val PRODUCT_IDS = listOf("pro_1_month", "pro_3_months")

class StoreViewModel(
    private val billingClient: BillingClientWrapper,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher),
) : ViewModel() {
//    val purchaseState: SharedFlow<PurchaseState> = billingClient.purchaseState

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

    fun queryProducts() {
        coroutineScope.launch {
            val products = billingClient.queryProducts(productIds = PRODUCT_IDS)
            _state.update {
                it.copy(
                    products = products,
                    subscriptionsDataState = if (products.isEmpty()) {
                        SubscriptionsDataState.Error(message = "No products found")
                    } else {
                        SubscriptionsDataState.Success(products)
                    },
                )
            }
        }
    }

    fun buyProduct(activity: Activity, product: ProductInfo) {
        billingClient.launchPurchaseFlow(activity = activity, productInfo = product)
    }

    fun subscribe(activity: Activity, string: String) {
        coroutineScope.launch {

        }
    }
}