package com.sergius.billing.data.model

sealed class SubscriptionsDataState {
    object Loading : SubscriptionsDataState()
    data class Success(val products: List<ProductInfo>) : SubscriptionsDataState()
    data class Error(val message: String) : SubscriptionsDataState()
}