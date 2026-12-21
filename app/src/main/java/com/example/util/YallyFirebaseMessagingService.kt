package com.example.util

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.firebase.messaging.messaging

/**
 * Receives Firebase Cloud Messaging (FCM) push notifications even when the app
 * is in the background or closed, and subscribes every device to the shared
 * broadcast topic so campaigns reach all users.
 */
class YallyFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "YallyFCM"
        const val BROADCAST_TOPIC = "all_users"

        fun subscribeToAllUsersTopic() {
            runCatching {
                Firebase.messaging.subscribeToTopic(BROADCAST_TOPIC)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Log.d(TAG, "Subscribed to FCM topic: $BROADCAST_TOPIC")
                        } else {
                            Log.w(TAG, "Failed to subscribe to topic $BROADCAST_TOPIC", task.exception)
                        }
                    }
            }.onFailure { err ->
                Log.w(TAG, "Unable to initiate topic subscription", err)
            }
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Refreshed FCM token received (length=${token.length})")
        subscribeToAllUsersTopic()
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title
            ?: message.data["title"]
            ?: "YALLYMOVIES PLUS"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: message.data["message"]
            ?: return

        NotificationHelper.showCustomNotification(
            context = applicationContext,
            title = title,
            message = body
        )
    }
}
