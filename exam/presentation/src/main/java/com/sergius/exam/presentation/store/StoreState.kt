package com.sergius.exam.presentation.store

import com.sergius.billing.data.model.ProductInfo
import com.sergius.billing.data.model.SubscriptionsDataState

data class StoreState(
    var subscriptionsDataState: SubscriptionsDataState = SubscriptionsDataState.Loading,
    val products: List<ProductInfo> = emptyList(),
)
