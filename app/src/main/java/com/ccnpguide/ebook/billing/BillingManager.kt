package com.ccnpguide.ebook.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.ccnpguide.ebook.data.local.EntitlementPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class BillingUiState(
    val isBillingReady: Boolean = false,
    val isConnecting: Boolean = false,
    val isProcessingPurchase: Boolean = false,
    val displayPrice: String = BillingManager.FALLBACK_PRICE_INR,
    val productTitle: String = "Master Your CCNP Routing & Switching (2 eBooks)",
    val statusMessage: String? = null,
    val isError: Boolean = false
)

class BillingManager(
    context: Context,
    private val entitlementPreferences: EntitlementPreferences
) {
    companion object {
        const val PRODUCT_ID_FULL_COMBO = "ccnp_combo_full_unlock"
        const val FALLBACK_PRICE_INR = "₹149"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    @Volatile
    private var cachedProductDetails: ProductDetails? = null

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    scope.launch { handlePurchases(purchases, fromRestore = false) }
                } else {
                    _state.update { it.copy(isProcessingPurchase = false) }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update {
                    it.copy(
                        isProcessingPurchase = false,
                        statusMessage = "Purchase canceled. Free preview chapters remain available offline.",
                        isError = false
                    )
                }
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                scope.launch {
                    queryExistingPurchases(showRestoreFeedback = true)
                }
            }
            else -> {
                _state.update {
                    it.copy(
                        isProcessingPurchase = false,
                        statusMessage = friendlyBillingError(billingResult),
                        isError = true
                    )
                }
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .enableAutoServiceReconnection()
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            queryProductDetails()
            scope.launch { queryExistingPurchases(showRestoreFeedback = false) }
            return
        }
        if (_state.value.isConnecting) return

        _state.update { it.copy(isConnecting = true) }
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    _state.update {
                        it.copy(
                            isBillingReady = true,
                            isConnecting = false,
                            statusMessage = null,
                            isError = false
                        )
                    }
                    queryProductDetails()
                    scope.launch { queryExistingPurchases(showRestoreFeedback = false) }
                } else {
                    _state.update {
                        it.copy(
                            isBillingReady = false,
                            isConnecting = false
                        )
                    }
                }
            }

            override fun onBillingServiceDisconnected() {
                // Automatic service reconnection is enabled; update connection state for UI clarity.
                _state.update { it.copy(isBillingReady = false, isConnecting = false) }
            }
        })
    }

    fun onResume() {
        if (billingClient.isReady) {
            scope.launch { queryExistingPurchases(showRestoreFeedback = false) }
        } else {
            startConnection()
        }
    }

    fun queryProductDetails() {
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PRODUCT_ID_FULL_COMBO)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, queryProductDetailsResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val details = queryProductDetailsResult.productDetailsList
                    .firstOrNull { it.productId == PRODUCT_ID_FULL_COMBO }
                cachedProductDetails = details
                if (details != null) {
                    val offerPrice = details.oneTimePurchaseOfferDetailsList
                        ?.firstOrNull()
                        ?.formattedPrice
                        ?: details.oneTimePurchaseOfferDetails?.formattedPrice
                    _state.update {
                        it.copy(
                            displayPrice = offerPrice ?: FALLBACK_PRICE_INR,
                            productTitle = details.name.ifBlank { it.productTitle }
                        )
                    }
                }
            }
        }
    }

    fun launchPurchaseFlow(activity: Activity) {
        if (!billingClient.isReady) {
            _state.update {
                it.copy(
                    statusMessage = "Connecting to Google Play Billing… Ensure Play Store is available and signed in.",
                    isError = true
                )
            }
            startConnection()
            return
        }

        val details = cachedProductDetails
        if (details == null) {
            _state.update {
                it.copy(
                    isProcessingPurchase = true,
                    statusMessage = "Fetching ₹149 product details from Google Play…",
                    isError = false
                )
            }
            val params = QueryProductDetailsParams.newBuilder()
                .setProductList(
                    listOf(
                        QueryProductDetailsParams.Product.newBuilder()
                            .setProductId(PRODUCT_ID_FULL_COMBO)
                            .setProductType(BillingClient.ProductType.INAPP)
                            .build()
                    )
                )
                .build()
            billingClient.queryProductDetailsAsync(params) { billingResult, result ->
                val fetched = result.productDetailsList
                    .firstOrNull { it.productId == PRODUCT_ID_FULL_COMBO }
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && fetched != null) {
                    cachedProductDetails = fetched
                    launchWithProductDetails(activity, fetched)
                } else {
                    _state.update {
                        it.copy(
                            isProcessingPurchase = false,
                            statusMessage = "Product '$PRODUCT_ID_FULL_COMBO' is not configured on Play Console for this build yet. Configure the ₹149 SKU in Google Play Console to complete live checkout.",
                            isError = true
                        )
                    }
                }
            }
            return
        }

        launchWithProductDetails(activity, details)
    }

    private fun launchWithProductDetails(activity: Activity, details: ProductDetails) {
        val offerToken = details.oneTimePurchaseOfferDetailsList
            ?.firstOrNull()
            ?.offerToken
            ?: details.oneTimePurchaseOfferDetails?.offerToken

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (!offerToken.isNullOrBlank()) {
            productParamsBuilder.setOfferToken(offerToken)
        }

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        _state.update { it.copy(isProcessingPurchase = true, statusMessage = null, isError = false) }
        val launchResult = billingClient.launchBillingFlow(activity, billingFlowParams)
        if (launchResult.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.update {
                it.copy(
                    isProcessingPurchase = false,
                    statusMessage = friendlyBillingError(launchResult),
                    isError = true
                )
            }
        }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            _state.update {
                it.copy(
                    statusMessage = "Google Play Billing is unavailable offline or on devices without Play Store.",
                    isError = true
                )
            }
            startConnection()
            return
        }
        scope.launch {
            queryExistingPurchases(showRestoreFeedback = true)
        }
    }

    fun clearMessage() {
        _state.update { it.copy(statusMessage = null, isError = false) }
    }

    private suspend fun queryExistingPurchases(showRestoreFeedback: Boolean) {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        billingClient.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                scope.launch {
                    val foundOwned = handlePurchases(purchases, fromRestore = showRestoreFeedback)
                    if (showRestoreFeedback && !foundOwned) {
                        _state.update {
                            it.copy(
                                isProcessingPurchase = false,
                                statusMessage = "No previous ₹149 purchase found on this Google Play account.",
                                isError = false
                            )
                        }
                    }
                }
            } else if (showRestoreFeedback) {
                _state.update {
                    it.copy(
                        isProcessingPurchase = false,
                        statusMessage = friendlyBillingError(billingResult),
                        isError = true
                    )
                }
            }
        }
    }

    private suspend fun handlePurchases(
        purchases: List<Purchase>,
        fromRestore: Boolean
    ): Boolean {
        val matchingPurchase = purchases.firstOrNull { purchase ->
            purchase.products.contains(PRODUCT_ID_FULL_COMBO)
        } ?: return false

        when (matchingPurchase.purchaseState) {
            Purchase.PurchaseState.PURCHASED -> {
                if (!matchingPurchase.isAcknowledged) {
                    val ackParams = AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(matchingPurchase.purchaseToken)
                        .build()
                    val ackResult = withContext(Dispatchers.IO) {
                        billingClient.acknowledgePurchase(ackParams)
                    }
                    if (ackResult.responseCode != BillingClient.BillingResponseCode.OK) {
                        _state.update {
                            it.copy(
                                isProcessingPurchase = false,
                                statusMessage = "Purchase received, awaiting acknowledgement: ${ackResult.debugMessage}",
                                isError = true
                            )
                        }
                        return true
                    }
                }
                entitlementPreferences.saveUnlockedPurchase(
                    purchaseToken = matchingPurchase.purchaseToken,
                    orderId = matchingPurchase.orderId,
                    purchaseTimeMillis = matchingPurchase.purchaseTime
                )
                _state.update {
                    it.copy(
                        isProcessingPurchase = false,
                        statusMessage = if (fromRestore) {
                            "Purchase restored! All 247 pages are unlocked offline."
                        } else {
                            "Thank you! Full 2-eBook Combo unlocked for offline reading."
                        },
                        isError = false
                    )
                }
                return true
            }
            Purchase.PurchaseState.PENDING -> {
                entitlementPreferences.setPendingPurchase(true)
                _state.update {
                    it.copy(
                        isProcessingPurchase = false,
                        statusMessage = "Payment is pending in Google Play. Full access will unlock automatically once payment settles.",
                        isError = false
                    )
                }
                return true
            }
            else -> {
                _state.update { it.copy(isProcessingPurchase = false) }
                return false
            }
        }
    }

    private fun friendlyBillingError(result: BillingResult): String {
        return when (result.responseCode) {
            BillingClient.BillingResponseCode.BILLING_UNAVAILABLE ->
                "Google Play Billing is unavailable on this device. Sign in to Google Play Store to purchase."
            BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE,
            BillingClient.BillingResponseCode.NETWORK_ERROR ->
                "Network connection needed to reach Google Play checkout. Once unlocked, all 247 pages work 100% offline."
            BillingClient.BillingResponseCode.ITEM_UNAVAILABLE ->
                "In-app product '$PRODUCT_ID_FULL_COMBO' (₹149) was not found in Play Store."
            else -> result.debugMessage.ifBlank {
                "Play Billing error (code ${result.responseCode})."
            }
        }
    }

    fun destroy() {
        runCatching { billingClient.endConnection() }
    }
}
