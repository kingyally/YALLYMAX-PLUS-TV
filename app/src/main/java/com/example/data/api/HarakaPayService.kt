package com.example.data.api

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class HarakaPayResponse(
    val success: Boolean,
    val orderId: String,
    val message: String,
    val amount: Int = 0,
    val status: String = "processing",
    val error: String? = null,
    val transactionId: String = orderId,
    val reference: String = orderId
)

data class HarakaPayStatusResponse(
    val success: Boolean,
    val status: String, // "processing", "pending", "completed", "successful", "paid", "failed", "cancelled", "expired"
    val orderId: String,
    val amount: Int = 0,
    val completedAt: String? = null,
    val error: String? = null
) {
    val normalizedStatus: String
        get() = status.trim().lowercase()

    val isPaid: Boolean
        get() = success && normalizedStatus in PAID_STATUSES

    val isTerminalFailure: Boolean
        get() = normalizedStatus in FAILED_STATUSES

    fun matchesExpectedAmount(expectedAmount: Int): Boolean {
        // Some status payloads omit amount (0); when provided, require it covers the plan price.
        return amount <= 0 || amount >= expectedAmount
    }

    companion object {
        private val PAID_STATUSES = setOf("completed", "successful", "paid", "success")
        private val FAILED_STATUSES = setOf("failed", "cancelled", "canceled", "expired", "rejected", "error")
    }
}

object HarakaPayService {
    private const val TAG = "HarakaPayService"
    private const val BASE_URL = "https://harakapay.net/api/v1"
    private val TZ_PHONE_REGEX = Regex("^0[67]\\d{8}$")

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .connectionPool(okhttp3.ConnectionPool(5, 5, TimeUnit.MINUTES))
        .build()

    /**
     * Pre-warms DNS and TLS connection when the payment dialog opens so tapping "Pay Now"
     * dispatches the USSD Push immediately without handshake latency.
     */
    suspend fun warmUpConnection() = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url("$BASE_URL/status/warmup")
                .head()
                .build()
            client.newCall(req).execute().use { /* connection cached in pool */ }
        }
    }

    /**
     * Initiates real live automatic USSD Push payment via HarakaPay (harakapay.net/api/v1/collect)
     */
    suspend fun requestUssdPushPayment(
        apiKey: String,
        merchantId: String? = null,
        phoneNumber: String,
        amountTzs: Int,
        planName: String = "",
        provider: String = ""
    ): HarakaPayResponse = withContext(Dispatchers.IO) {
        val trimmedKey = apiKey.trim()
        val sanitizedPhone = sanitizeTanzanianPhone(phoneNumber)
        val validAmount = amountTzs.coerceAtLeast(200)

        if (trimmedKey.isEmpty()) {
            return@withContext HarakaPayResponse(
                success = false,
                orderId = "",
                message = "Mfumo wa malipo haujasanidiwa bado. Tafadhali wasiliana na huduma kwa wateja.",
                amount = validAmount,
                status = "failed",
                error = "Missing API key"
            )
        }

        if (!isValidTanzanianPhone(sanitizedPhone)) {
            return@withContext HarakaPayResponse(
                success = false,
                orderId = "",
                message = "Namba ya simu si sahihi. Tumia mfumo wa 07XXXXXXXX au 06XXXXXXXX.",
                amount = validAmount,
                status = "failed",
                error = "Invalid phone number"
            )
        }

        val jsonPayload = JSONObject().apply {
            put("phone", sanitizedPhone)
            put("amount", validAmount)
        }

        try {
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = jsonPayload.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url("$BASE_URL/collect")
                .addHeader("X-API-Key", trimmedKey)
                .addHeader("Accept", "application/json")
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build()

            Log.d(TAG, "Requesting HarakaPay USSD Push: amount=$validAmount at $BASE_URL/collect")

            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string().orEmpty().trim()
                Log.d(TAG, "HarakaPay collect HTTP ${response.code}")

                val json = if (responseBody.startsWith("{")) {
                    runCatching { JSONObject(responseBody) }.getOrNull()
                } else null

                if (json != null) {
                    val isSuccess = json.optBoolean("success", false)
                    val orderId = json.optString("order_id", "")
                        .ifBlank { json.optString("orderId", "") }
                        .ifBlank { json.optJSONObject("data")?.optString("order_id", "").orEmpty() }
                    val msg = json.optString("message", "")
                    val err = json.optString("error", "").takeIf { it.isNotBlank() && it != "null" }

                    if (response.isSuccessful && isSuccess && orderId.isNotBlank()) {
                        return@withContext HarakaPayResponse(
                            success = true,
                            orderId = orderId.trim(),
                            message = msg.ifBlank {
                                "Ombi la USSD Push limetumwa kwenye simu yako. Weka PIN kukamilisha malipo."
                            },
                            amount = validAmount,
                            status = "processing"
                        )
                    } else {
                        val failureMsg = err ?: msg.ifBlank {
                            "Ombi la malipo halikufanikiwa (HTTP ${response.code})."
                        }
                        return@withContext HarakaPayResponse(
                            success = false,
                            orderId = "",
                            message = failureMsg,
                            amount = validAmount,
                            status = "failed",
                            error = failureMsg
                        )
                    }
                } else {
                    return@withContext HarakaPayResponse(
                        success = false,
                        orderId = "",
                        message = "Jibu lisilotarajiwa kutoka mfumo wa malipo (HTTP ${response.code}). Jaribu tena.",
                        amount = validAmount,
                        status = "failed",
                        error = "HTTP ${response.code}"
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "HarakaPay collect error: ${e.message}", e)
            return@withContext HarakaPayResponse(
                success = false,
                orderId = "",
                message = "Hitilafu ya mtandao wakati wa malipo. Tafadhali jaribu tena.",
                amount = validAmount,
                status = "error",
                error = e.localizedMessage
            )
        }
    }

    /**
     * Polls the live transaction status from HarakaPay (harakapay.net/api/v1/status/{orderId})
     */
    suspend fun checkPaymentStatus(
        apiKey: String,
        orderId: String
    ): HarakaPayStatusResponse = withContext(Dispatchers.IO) {
        val trimmedKey = apiKey.trim()
        val trimmedOrderId = orderId.trim()

        if (trimmedOrderId.isBlank()) {
            return@withContext HarakaPayStatusResponse(false, "invalid", orderId, error = "Order ID haipo")
        }
        if (trimmedKey.isBlank()) {
            return@withContext HarakaPayStatusResponse(false, "invalid", trimmedOrderId, error = "API Key haipo")
        }

        val encodedOrderId = runCatching {
            java.net.URLEncoder.encode(trimmedOrderId, "UTF-8")
        }.getOrDefault(trimmedOrderId)

        try {
            val request = Request.Builder()
                .url("$BASE_URL/status/$encodedOrderId")
                .addHeader("X-API-Key", trimmedKey)
                .addHeader("Accept", "application/json")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string().orEmpty().trim()
                Log.d(TAG, "HarakaPay status HTTP ${response.code} for orderId=$trimmedOrderId")

                val json = if (responseBody.startsWith("{")) {
                    runCatching { JSONObject(responseBody) }.getOrNull()
                } else null

                if (json != null) {
                    val isSuccess = response.isSuccessful && json.optBoolean("success", false)
                    val paymentObj = json.optJSONObject("payment") ?: json.optJSONObject("data")
                    val status = paymentObj?.optString("status", "")
                        ?.takeIf { it.isNotBlank() }
                        ?: json.optString("status", "processing").ifBlank { "processing" }
                    val amount = paymentObj?.optInt("amount", 0)
                        ?.takeIf { it > 0 }
                        ?: json.optInt("amount", 0)
                    val completedAt = (paymentObj?.optString("completed_at", "")
                        ?.takeIf { it.isNotBlank() && it != "null" }
                        ?: json.optString("completed_at", "").takeIf { it.isNotBlank() && it != "null" })
                    val err = json.optString("error", "").takeIf { it.isNotBlank() && it != "null" }
                        ?: json.optString("message", "").takeIf { !isSuccess && it.isNotBlank() && it != "null" }

                    return@withContext HarakaPayStatusResponse(
                        success = isSuccess,
                        status = status.trim().lowercase(),
                        orderId = trimmedOrderId,
                        amount = amount,
                        completedAt = completedAt,
                        error = err
                    )
                }

                return@withContext HarakaPayStatusResponse(
                    success = false,
                    status = "unknown",
                    orderId = trimmedOrderId,
                    error = "Seva ya malipo ilirudisha HTTP ${response.code}"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "HarakaPay status check error: ${e.message}", e)
            return@withContext HarakaPayStatusResponse(
                success = false,
                status = "unknown",
                orderId = trimmedOrderId,
                error = "Hitilafu ya mtandao wakati wa kuthibitisha malipo."
            )
        }
    }

    /**
     * Sanitizes phone format to Tanzanian 10-digit standard: 0XXXXXXXXX (e.g. 0655779081)
     */
    fun sanitizeTanzanianPhone(phone: String): String {
        val clean = phone.filter { it.isDigit() }
        return when {
            clean.startsWith("255") && clean.length == 12 -> "0" + clean.substring(3)
            clean.startsWith("0") && clean.length == 10 -> clean
            clean.length == 9 -> "0$clean"
            else -> clean
        }
    }

    /**
     * Validates Tanzanian mobile money numbers (06XXXXXXXX / 07XXXXXXXX).
     */
    fun isValidTanzanianPhone(phone: String): Boolean {
        return TZ_PHONE_REGEX.matches(sanitizeTanzanianPhone(phone))
    }
}
