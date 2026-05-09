package com.sergius.exam.presentation.store

import com.sergius.billing.data.model.SubscriptionsDataState

data class StoreState(
    val subscriptionsDataState: SubscriptionsDataState = SubscriptionsDataState.Loading,
    val isPremiumUser: Boolean = false,
    val purchaseStartTime: String? = null,
    val purchaseEndTime: String? = null
)
