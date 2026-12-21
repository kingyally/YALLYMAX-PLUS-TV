package com.example.data.remote

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Cloud persistence repository backed by the provisioned named Firestore database.
 * Keeps user accounts, active subscriptions, and payment history durable across
 * app updates, reinstalls, and phone switches.
 */
class CloudSyncRepository(
    private val db: FirebaseFirestore
) {
    companion object {
        private const val COLLECTION_USERS = "users"
        private const val COLLECTION_PAYMENTS = "payments"
        private const val COLLECTION_NOTIFICATIONS = "notifications"
        private val VALID_PAYMENT_STATUSES = setOf("pending", "completed", "failed", "timeout")

        fun create(context: Context): CloudSyncRepository {
            val databaseId = context.getString(R.string.firestore_database_id)
            return CloudSyncRepository(FirebaseFirestore.getInstance(databaseId))
        }

        fun sanitizeDocId(raw: String, fallbackPrefix: String = "pay"): String {
            val cleaned = raw.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_").take(120)
            return cleaned.ifEmpty { "${fallbackPrefix}_${System.currentTimeMillis()}" }
        }
    }

    private fun requireUserId(): String {
        return Firebase.auth.currentUser?.uid
            ?: throw IllegalStateException("Mtumiaji hajaingia kwenye akaunti ya cloud.")
    }

    fun currentAuthUser(): FirebaseUser? = runCatching { Firebase.auth.currentUser }.getOrNull()

    suspend fun upsertUserProfile(
        firebaseUser: FirebaseUser,
        phoneOverride: String? = null
    ): Result<CloudUserProfile> {
        val uid = sanitizeDocId(firebaseUser.uid, "user")
        val docRef = db.collection(COLLECTION_USERS).document(uid)
        val path = "$COLLECTION_USERS/$uid"
        return try {
            val displayName = (firebaseUser.displayName?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: firebaseUser.email?.substringBefore("@")?.takeIf { it.isNotEmpty() }
                ?: "Mtumiaji wa YallyMovies")
                .take(120)
            val email = (firebaseUser.email?.trim() ?: "").take(160)
            val photoUrl = (firebaseUser.photoUrl?.toString()?.trim() ?: "").take(600)
            val phoneClean = phoneOverride?.trim()?.take(30)

            db.runTransaction { tx ->
                val snapshot = tx.get(docRef)
                if (!snapshot.exists()) {
                    val createMap = mapOf(
                        "userId" to uid,
                        "fullName" to displayName,
                        "email" to email,
                        "phoneNumber" to (phoneClean ?: ""),
                        "photoUrl" to photoUrl,
                        "subscriptionActive" to false,
                        "subscriptionPlan" to "",
                        "subscribedUntilMillis" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    tx.set(docRef, createMap)
                    CloudUserProfile(
                        userId = uid,
                        fullName = displayName,
                        email = email,
                        phoneNumber = phoneClean ?: "",
                        photoUrl = photoUrl,
                        subscriptionActive = false,
                        subscriptionPlan = "",
                        subscribedUntilMillis = 0L
                    )
                } else {
                    val existing = snapshot.toObject(
                        CloudUserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: CloudUserProfile(userId = uid)

                    val resolvedPhone = if (!phoneClean.isNullOrEmpty()) phoneClean else existing.phoneNumber.take(30)
                    val resolvedName = existing.fullName.ifBlank { displayName }.take(120)
                    val resolvedPhoto = existing.photoUrl.ifBlank { photoUrl }.take(600)

                    val updateMap = mapOf(
                        "fullName" to resolvedName,
                        "email" to email.ifBlank { existing.email.take(160) },
                        "phoneNumber" to resolvedPhone,
                        "photoUrl" to resolvedPhoto,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    tx.update(docRef, updateMap)
                    existing.copy(
                        userId = uid,
                        fullName = resolvedName,
                        email = email.ifBlank { existing.email },
                        phoneNumber = resolvedPhone,
                        photoUrl = resolvedPhoto
                    )
                }
            }.await().let { Result.success(it) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserPhone(phoneNumber: String): Result<Unit> {
        return try {
            val uid = sanitizeDocId(requireUserId(), "user")
            val cleanPhone = phoneNumber.trim().take(30)
            if (cleanPhone.isEmpty()) return Result.success(Unit)
            val path = "$COLLECTION_USERS/$uid"
            db.collection(COLLECTION_USERS).document(uid).update(
                mapOf(
                    "phoneNumber" to cleanPhone,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, COLLECTION_USERS)
            Result.failure(e)
        }
    }

    suspend fun updateSubscription(
        planName: String,
        expiryMillis: Long,
        phoneNumber: String? = null
    ): Result<Unit> {
        return try {
            val uid = sanitizeDocId(requireUserId(), "user")
            val path = "$COLLECTION_USERS/$uid"
            val boundedExpiry = expiryMillis.coerceIn(0L, 9_999_999_999_999L)
            val cleanPlan = planName.trim().take(100)
            val updates = mutableMapOf<String, Any>(
                "subscriptionActive" to (boundedExpiry > System.currentTimeMillis()),
                "subscriptionPlan" to cleanPlan,
                "subscribedUntilMillis" to boundedExpiry,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val cleanPhone = phoneNumber?.trim()?.take(30)
            if (!cleanPhone.isNullOrEmpty()) {
                updates["phoneNumber"] = cleanPhone
            }
            db.collection(COLLECTION_USERS).document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, COLLECTION_USERS)
            Result.failure(e)
        }
    }

    suspend fun recordPayment(
        orderId: String,
        phoneNumber: String,
        planName: String,
        provider: String,
        amountTzs: Int,
        status: String
    ): Result<Unit> {
        return try {
            val uid = sanitizeDocId(requireUserId(), "user")
            val cleanOrderId = orderId.trim().ifEmpty { "pay_${System.currentTimeMillis()}" }.take(120)
            val docId = sanitizeDocId(cleanOrderId, "pay")
            val path = "$COLLECTION_PAYMENTS/$docId"
            val docRef = db.collection(COLLECTION_PAYMENTS).document(docId)
            val normalizedStatus = status.trim().lowercase().let {
                if (it in VALID_PAYMENT_STATUSES) it else "pending"
            }
            val safeAmount = amountTzs.toLong().coerceIn(0L, 100_000_000L)
            val safePhone = phoneNumber.trim().take(30)
            val safePlan = planName.trim().ifEmpty { "Kifurushi" }.take(100)
            val safeProvider = provider.trim().take(60)

            db.runTransaction { tx ->
                val snap = tx.get(docRef)
                if (!snap.exists()) {
                    tx.set(
                        docRef,
                        mapOf(
                            "userId" to uid,
                            "orderId" to cleanOrderId,
                            "phoneNumber" to safePhone,
                            "planName" to safePlan,
                            "provider" to safeProvider,
                            "amountTzs" to safeAmount,
                            "status" to normalizedStatus,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    tx.update(
                        docRef,
                        mapOf(
                            "phoneNumber" to safePhone,
                            "planName" to safePlan,
                            "provider" to safeProvider,
                            "amountTzs" to safeAmount,
                            "status" to normalizedStatus,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, COLLECTION_PAYMENTS)
            Result.failure(e)
        }
    }

    suspend fun deleteUserById(targetUserId: String): Result<Unit> {
        val docId = sanitizeDocId(targetUserId, "user")
        val path = "$COLLECTION_USERS/$docId"
        return try {
            db.collection(COLLECTION_USERS).document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeCurrentUser(userId: String): Flow<CloudUserProfile?> {
        val docId = sanitizeDocId(userId, "user")
        val path = "$COLLECTION_USERS/$docId"
        return db.collection(COLLECTION_USERS)
            .document(docId)
            .snapshots()
            .map { snap ->
                if (!snap.exists()) null
                else snap.toObject(
                    CloudUserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreErr == null && error is CancellationException) throw error
                handleFirestoreError(
                    (firestoreErr ?: (error as? Exception ?: Exception(error.message))),
                    OperationType.GET,
                    path
                )
                emit(null)
            }
    }

    fun observeMyPayments(userId: String): Flow<List<CloudPaymentRecord>> {
        val uid = userId.trim()
        if (uid.isEmpty()) return flowOf(emptyList())
        return db.collection(COLLECTION_PAYMENTS)
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    doc.toObject(
                        CloudPaymentRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedByDescending { it.updatedAt?.toDate()?.time ?: it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { error ->
                val firestoreErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreErr == null && error is CancellationException) throw error
                handleFirestoreError(
                    (firestoreErr ?: (error as? Exception ?: Exception(error.message))),
                    OperationType.LIST,
                    COLLECTION_PAYMENTS
                )
                emit(emptyList())
            }
    }

    fun observeAllUsersForAdmin(): Flow<List<CloudUserProfile>> {
        return db.collection(COLLECTION_USERS)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    doc.toObject(
                        CloudUserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { error ->
                val firestoreErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreErr == null && error is CancellationException) throw error
                handleFirestoreError(
                    (firestoreErr ?: (error as? Exception ?: Exception(error.message))),
                    OperationType.LIST,
                    COLLECTION_USERS
                )
                emit(emptyList())
            }
    }

    fun observeAllPaymentsForAdmin(): Flow<List<CloudPaymentRecord>> {
        return db.collection(COLLECTION_PAYMENTS)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    doc.toObject(
                        CloudPaymentRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedByDescending { it.updatedAt?.toDate()?.time ?: it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { error ->
                val firestoreErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreErr == null && error is CancellationException) throw error
                handleFirestoreError(
                    (firestoreErr ?: (error as? Exception ?: Exception(error.message))),
                    OperationType.LIST,
                    COLLECTION_PAYMENTS
                )
                emit(emptyList())
            }
    }

    suspend fun publishBroadcastNotification(
        id: String,
        title: String,
        message: String
    ): Result<Unit> {
        return try {
            val uid = sanitizeDocId(requireUserId(), "admin")
            val docId = sanitizeDocId(id, "ntf")
            val safeTitle = title.trim().ifEmpty { "YALLYMOVIES PLUS" }.take(120)
            val safeMessage = message.trim().ifEmpty { "Tazama filamu na chaneli mpya!" }.take(500)
            val path = "$COLLECTION_NOTIFICATIONS/$docId"
            db.collection(COLLECTION_NOTIFICATIONS).document(docId).set(
                mapOf(
                    "title" to safeTitle,
                    "message" to safeMessage,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, COLLECTION_NOTIFICATIONS)
            Result.failure(e)
        }
    }

    fun observeBroadcastNotifications(): Flow<List<CloudBroadcastNotification>> {
        return db.collection(COLLECTION_NOTIFICATIONS)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    doc.toObject(
                        CloudBroadcastNotification::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { error ->
                val firestoreErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreErr == null && error is CancellationException) throw error
                handleFirestoreError(
                    (firestoreErr ?: (error as? Exception ?: Exception(error.message))),
                    OperationType.LIST,
                    COLLECTION_NOTIFICATIONS
                )
                emit(emptyList())
            }
    }
}
