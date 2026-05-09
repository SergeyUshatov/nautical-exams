package com.sergius.billing.data.model

sealed interface PurchaseState {
    object Success : PurchaseState
    object UserCanceled : PurchaseState
    data class Error(val message: String, val responseCode: Int) : PurchaseState
    object Pending : PurchaseState
}