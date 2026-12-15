package com.ccnpguide.ebook.billing

import android.app.Activity
import com.ccnpguide.ebook.BuildConfig
import com.ccnpguide.ebook.data.local.EntitlementPreferences
import com.razorpay.Checkout
import com.razorpay.PaymentData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject

data class RazorpayUiState(
    val isConfigured: Boolean = false,
    val isProcessing: Boolean = false,
    val displayAmountInr: String = "₹149",
    val lastPaymentId: String? = null,
    val statusMessage: String? = null,
    val isError: Boolean = false
)

class RazorpayPaymentManager(
    private val entitlementPreferences: EntitlementPreferences
) {
    companion object {
        const val AMOUNT_PAISE = 14900 // ₹149.00
        const val CURRENCY = "INR"
        private const val PLACEHOLDER_KEY = "MY_RAZORPAY_KEY_ID"

        fun isValidRazorpayKey(keyId: String): Boolean {
            val trimmed = keyId.trim()
            return trimmed.isNotEmpty() &&
                trimmed != PLACEHOLDER_KEY &&
                trimmed.startsWith("rzp_")
        }

        fun buildCheckoutOptions(): JSONObject {
            return JSONObject().apply {
                put("name", "CCNP Guide")
                put("description", "CCNP Routing & Switching 2-eBook Combo")
                put("currency", CURRENCY)
                put("amount", AMOUNT_PAISE)
                put("send_sms_hash", true)
                put(
                    "theme",
                    JSONObject().apply {
                        put("color", "#1D6FEB")
                    }
                )
                put(
                    "retry",
                    JSONObject().apply {
                        put("enabled", true)
                        put("max_count", 3)
                    }
                )
                put(
                    "notes",
                    JSONObject().apply {
                        put("product_sku", BillingManager.PRODUCT_ID_FULL_COMBO)
                    }
                )
            }
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(
        RazorpayUiState(isConfigured = isValidRazorpayKey(BuildConfig.RAZORPAY_KEY_ID))
    )
    val state: StateFlow<RazorpayUiState> = _state.asStateFlow()

    fun startCheckout(activity: Activity) {
        val keyId = BuildConfig.RAZORPAY_KEY_ID.trim()
        if (!isValidRazorpayKey(keyId)) {
            _state.update {
                it.copy(
                    isConfigured = false,
                    isProcessing = false,
                    statusMessage = "Razorpay Key ID is not configured yet. Add RAZORPAY_KEY_ID in the Secrets panel in AI Studio to enable UPI, Card & Netbanking checkout.",
                    isError = true
                )
            }
            return
        }

        _state.update { it.copy(isConfigured = true, isProcessing = true, statusMessage = null, isError = false) }
        try {
            val checkout = Checkout()
            checkout.setKeyID(keyId)
            checkout.open(activity, buildCheckoutOptions())
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isProcessing = false,
                    statusMessage = "Unable to start Razorpay checkout: ${e.localizedMessage ?: "Unknown error"}",
                    isError = true
                )
            }
        }
    }

    fun handlePaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        val verifiedId = razorpayPaymentId?.takeIf { it.isNotBlank() }
            ?: paymentData?.paymentId?.takeIf { it.isNotBlank() }

        if (verifiedId == null) {
            _state.update {
                it.copy(
                    isProcessing = false,
                    statusMessage = "Payment completed without a valid Razorpay payment ID.",
                    isError = true
                )
            }
            return
        }

        val orderRef = paymentData?.orderId?.takeIf { it.isNotBlank() } ?: "RZP-$verifiedId"
        scope.launch {
            entitlementPreferences.saveUnlockedPurchase(
                purchaseToken = verifiedId,
                orderId = orderRef,
                purchaseTimeMillis = System.currentTimeMillis()
            )
            _state.update {
                it.copy(
                    isProcessing = false,
                    lastPaymentId = verifiedId,
                    statusMessage = "Payment successful via Razorpay (ID: $verifiedId). Full offline access unlocked!",
                    isError = false
                )
            }
        }
    }

    fun handlePaymentError(code: Int, response: String?, @Suppress("UNUSED_PARAMETER") paymentData: PaymentData?) {
        val (message, isErr) = when (code) {
            Checkout.PAYMENT_CANCELED ->
                "Razorpay checkout was canceled. Free preview chapters remain available offline." to false
            Checkout.NETWORK_ERROR ->
                "Internet connection is required to complete Razorpay checkout. Once unlocked, all content works offline." to true
            else -> {
                val parsed = extractReadableError(response)
                (parsed ?: "Razorpay payment failed (code $code).") to true
            }
        }
        _state.update {
            it.copy(
                isProcessing = false,
                statusMessage = message,
                isError = isErr
            )
        }
    }

    fun clearMessage() {
        _state.update { it.copy(statusMessage = null, isError = false) }
    }

    private fun extractReadableError(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val json = JSONObject(raw)
            val errObj = json.optJSONObject("error")
            errObj?.optString("description")?.takeIf { it.isNotBlank() }
                ?: json.optString("description").takeIf { it.isNotBlank() }
                ?: raw
        }.getOrDefault(raw)
    }
}
