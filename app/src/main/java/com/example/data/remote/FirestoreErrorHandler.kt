package com.example.data.remote

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
    WRITE
}

/**
 * Logs structured Firestore operation diagnostics so permission or network issues
 * can be diagnosed quickly without crashing the app.
 */
fun handleFirestoreError(error: Exception, operationType: OperationType, path: String?) {
    val user = runCatching { Firebase.auth.currentUser }.getOrNull()
    val providerArray = JSONArray()
    user?.providerData?.forEach { info ->
        providerArray.put(
            JSONObject()
                .put("providerId", info.providerId)
                .put("email", info.email ?: "")
                .put("displayName", info.displayName ?: "")
        )
    }

    val payload = JSONObject()
        .put("error", error.message ?: error.javaClass.simpleName)
        .put("operationType", operationType.name)
        .put("path", path ?: "")
        .put(
            "authInfo",
            JSONObject()
                .put("uid", user?.uid ?: "")
                .put("email", user?.email ?: "")
                .put("emailVerified", user?.isEmailVerified ?: false)
                .put("providerInfo", providerArray)
        )

    Log.e("FirestoreError", payload.toString(), error)
}
