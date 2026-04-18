package com.sergius.billing.data

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.queryProductDetails
import com.sergius.billing.data.model.ProductInfo
import com.sergius.billing.data.model.PurchaseState
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import timber.log.Timber
import kotlin.coroutines.resume

private const val TAG = "BillingClientWrapper"

class BillingClientWrapper(
    context: Context,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val externalScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher)
) : PurchasesUpdatedListener, BillingClientStateListener {
    private val _purchaseState = MutableSharedFlow<PurchaseState>()
    val purchaseState: SharedFlow<PurchaseState> = _purchaseState.asSharedFlow()

    private val pendingPurchasesParams = PendingPurchasesParams.newBuilder()
        .enablePrepaidPlans()
        .enableOneTimeProducts()
        .build()

    private val billingClient = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases(pendingPurchasesParams)
        .enableAutoServiceReconnection()
        .build()

    suspend fun queryProducts(productIds: List<String>): List<ProductInfo> {
        if (!billingClient.isReady) {
            Timber.e("%s - Cannot query products, BillingClient is not connected.", TAG)
            return emptyList()
        }

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                productIds.map { productId ->
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(productId)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
                }
            )
            .build()

        val result = billingClient.queryProductDetails(params)
        val productDetailsList = result.productDetailsList

        if (productDetailsList == null) {
            Timber.e("%s - Query products failed: ${result.billingResult.debugMessage}", TAG)
            return emptyList()
        }

        return productDetailsList.map { details ->
            val offerToken = if (details.productType == BillingClient.ProductType.SUBS) {
                details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            } else {
                null
            }
            val price = when (details.productType) {
                BillingClient.ProductType.SUBS ->
                    details.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.pricingPhases
                        ?.pricingPhaseList
                        ?.firstOrNull()
                        ?.formattedPrice ?: "N/A"

                else ->
                    details.oneTimePurchaseOfferDetails?.formattedPrice ?: "N/A"
            }

            ProductInfo(
                id = details.productId,
                title = details.name,
                description = details.description,
                price = price,
                offerToken = offerToken,
                originalProductDetails = details,
            )
        }
    }

    fun launchPurchaseFlow(activity: Activity, productInfo: ProductInfo) {
        if (!billingClient.isReady) {
            Timber.e("%s - Cannot launch purchase, BillingClient is not connected.", TAG)
            externalScope.launch {
                _purchaseState.emit(PurchaseState.Error("Billing client not ready", -1))
            }
            return
        }

        val productDetailsParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(productInfo.originalProductDetails!!)


        productInfo.offerToken?.let { token ->
            productDetailsParamsBuilder.setOfferToken(token)
            Timber.d("%s - Setting offerToken: $token", TAG)
        }

        val productDetailsParamsList = listOf(productDetailsParamsBuilder.build())

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(productDetailsParamsList)
            .build()

        billingClient.launchBillingFlow(activity, billingFlowParams)
    }

    fun startConnection() {
        if (billingClient.isReady) {
            Timber.d("%s - BillingClient is already connected.", TAG)
            return
        }
        billingClient.startConnection(this)
    }

    override fun onBillingSetupFinished(billingResult: BillingResult) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            Timber.d("%s - BillingClient connection successful.", TAG)
        } else {
            Timber.e("%s - BillingClient connection failed: ${billingResult.debugMessage}", TAG)
        }
    }

    override fun onBillingServiceDisconnected() {
        Timber.w("%s - BillingClient connection lost. Retrying...", TAG)
        startConnection()
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: List<Purchase?>?) {
        externalScope.launch {
            when (billingResult.responseCode) {
                BillingClient.BillingResponseCode.OK -> {
                    purchases?.forEach { purchase ->
                        if (purchase?.purchaseState == Purchase.PurchaseState.PURCHASED) {
                            Timber.i("%s - Purchased: ${billingResult.debugMessage}; Response code: ${billingResult.responseCode}", TAG)
                            processPurchase(purchase)
                        } else if (purchase?.purchaseState == Purchase.PurchaseState.PENDING) {
                            Timber.w("%s - Purchase pending: ${billingResult.debugMessage}; Response code: ${billingResult.responseCode}", TAG)
                            _purchaseState.emit(PurchaseState.Pending)
                        }
                    }
                }

                BillingClient.BillingResponseCode.USER_CANCELED -> {
                    Timber.w("%s - Purchase canceled: ${billingResult.debugMessage}; Response code: ${billingResult.responseCode}", TAG)
                    _purchaseState.emit(PurchaseState.UserCanceled)
                }

                else -> {
                    Timber.e("%s - Purchase failed: ${billingResult.debugMessage}; Response code: ${billingResult.responseCode}", TAG)
                    _purchaseState.emit(PurchaseState.Error(billingResult.debugMessage, billingResult.responseCode))
                }
            }
        }
    }

    private suspend fun processPurchase(purchase: Purchase) {
        if (purchase.isAcknowledged) {
            // Purchase was already acknowledged. This can happen if the app restarts.
            // Still grant entitlement if not already granted.
            Timber.i("%s - Purchase already acknowledged.", TAG)
            _purchaseState.emit(PurchaseState.Success)
            return
        }

        val acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()

        val result = suspendCancellableCoroutine<BillingResult> { continuation ->
            billingClient.acknowledgePurchase(acknowledgePurchaseParams) { billingResult ->
                continuation.resume(billingResult)
            }
        }

        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
            Timber.i("%s - Purchase acknowledged successfully.", TAG)
            _purchaseState.emit(PurchaseState.Success)
            return
        }

        Timber.e("%s -Failed to acknowledge purchase: ${result.debugMessage}", TAG)
        _purchaseState.emit(PurchaseState.Error("Failed to acknowledge purchase", result.responseCode))
    }

}