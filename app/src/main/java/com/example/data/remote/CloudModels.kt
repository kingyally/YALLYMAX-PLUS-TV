package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val photoUrl: String = "",
    val subscriptionActive: Boolean = false,
    val subscriptionPlan: String = "",
    val subscribedUntilMillis: Long = 0L,
    @ServerTimestamp
    val createdAt: Timestamp? = null,
    @ServerTimestamp
    val updatedAt: Timestamp? = null
) {
    val hasActiveSubscription: Boolean
        get() = subscriptionActive && subscribedUntilMillis > System.currentTimeMillis()
}

@Keep
@IgnoreExtraProperties
data class CloudPaymentRecord(
    val userId: String = "",
    val orderId: String = "",
    val phoneNumber: String = "",
    val planName: String = "",
    val provider: String = "",
    val amountTzs: Long = 0L,
    val status: String = "pending",
    @ServerTimestamp
    val createdAt: Timestamp? = null,
    @ServerTimestamp
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudBroadcastNotification(
    @DocumentId
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val createdBy: String = "",
    @ServerTimestamp
    val createdAt: Timestamp? = null
)
