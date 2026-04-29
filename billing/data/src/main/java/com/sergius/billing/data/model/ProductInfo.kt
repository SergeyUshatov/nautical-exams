package com.sergius.billing.data.model

import com.android.billingclient.api.ProductDetails

data class ProductInfo(
    val id: String,
    val name: String,
    val title: String,
    val description: String,
    val price: String,
    val offerToken: String?,
    internal val originalProductDetails: ProductDetails? = null
)