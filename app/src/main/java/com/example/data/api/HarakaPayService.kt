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
    val status: String, // "processing", "completed", "successful", "failed", "cancelled"
    val orderId: String,
    val amount: Int = 0,
    val completedAt: String? = null,
    val error: String? = null
)

object HarakaPayService {
    private const val TAG = "HarakaPayService"
    private const val BASE_URL = "https://harakapay.net/api/v1"

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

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
        val sanitizedPhone = sanitizeTanzanianPhone(phoneNumber)
        val validAmount = if (amountTzs < 200) 200 else amountTzs

        val jsonPayload = JSONObject().apply {
            put("phone", sanitizedPhone)
            put("amount", validAmount)
        }

        try {
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = jsonPayload.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url("$BASE_URL/collect")
                .addHeader("X-API-Key", apiKey.trim())
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build()

            Log.d(TAG, "Requesting HarakaPay USSD Push: phone=$sanitizedPhone, amount=$validAmount at $BASE_URL/collect")

            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string() ?: ""
                Log.d(TAG, "HarakaPay collect code=${response.code}, body=$responseBody")

                if (responseBody.isNotEmpty()) {
                    val json = JSONObject(responseBody)
                    val isSuccess = json.optBoolean("success", false)
                    val orderId = json.optString("order_id", "")
                    val msg = json.optString("message", "")
                    val err = json.optString("error", null)

                    if (isSuccess && orderId.isNotEmpty()) {
                        return@withContext HarakaPayResponse(
                            success = true,
                            orderId = orderId,
                            message = if (msg.isNotEmpty()) msg else "USSD push imetumwa kwenye simu yako. Weka PIN kukamilisha malipo.",
                            amount = validAmount,
                            status = "processing"
                        )
                    } else {
                        return@withContext HarakaPayResponse(
                            success = false,
                            orderId = "",
                            message = err ?: msg.ifEmpty { "Ombi la malipo halikufanikiwa." },
                            amount = validAmount,
                            status = "failed",
                            error = err ?: msg
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "HarakaPay collect error: ${e.message}", e)
            return@withContext HarakaPayResponse(
                success = false,
                orderId = "",
                message = "Hitilafu ya mtandao ya HarakaPay: ${e.localizedMessage ?: "Tafadhali jaribu tena"}",
                amount = validAmount,
                status = "error",
                error = e.localizedMessage
            )
        }

        return@withContext HarakaPayResponse(
            success = false,
            orderId = "",
            message = "Huduma ya HarakaPay haikupokea ombi.",
            amount = validAmount,
            status = "failed"
        )
    }

    /**
     * Polls the live transaction status from HarakaPay (harakapay.net/api/v1/status/{orderId})
     */
    suspend fun checkPaymentStatus(
        apiKey: String,
        orderId: String
    ): HarakaPayStatusResponse = withContext(Dispatchers.IO) {
        if (orderId.isBlank()) {
            return@withContext HarakaPayStatusResponse(false, "invalid", orderId, error = "Order ID haipo")
        }

        try {
            val request = Request.Builder()
                .url("$BASE_URL/status/$orderId")
                .addHeader("X-API-Key", apiKey.trim())
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string() ?: ""
                Log.d(TAG, "HarakaPay status code=${response.code}, body=$responseBody")

                if (responseBody.isNotEmpty()) {
                    val json = JSONObject(responseBody)
                    val isSuccess = json.optBoolean("success", false)
                    val paymentObj = json.optJSONObject("payment")
                    val status = paymentObj?.optString("status", "processing") ?: "processing"
                    val amount = paymentObj?.optInt("amount", 0) ?: 0
                    val completedAt = paymentObj?.optString("completed_at", null)

                    return@withContext HarakaPayStatusResponse(
                        success = isSuccess,
                        status = status.lowercase(),
                        orderId = orderId,
                        amount = amount,
                        completedAt = completedAt
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "HarakaPay status check error: ${e.message}", e)
        }

        return@withContext HarakaPayStatusResponse(false, "unknown", orderId, error = "Haikuweza kuangalia hali ya malipo")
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
}
