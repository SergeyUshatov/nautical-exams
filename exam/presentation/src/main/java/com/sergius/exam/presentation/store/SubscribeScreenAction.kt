package com.sergius.exam.presentation.store

import com.sergius.billing.data.model.ProductInfo

interface SubscribeScreenAction {
    data class OnSubscribeClick(val productInfo: ProductInfo): SubscribeScreenAction
    data object OnQuerySubscriptionsTryAgainClick: SubscribeScreenAction
}