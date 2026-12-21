package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.ui.theme.CinemaGold
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Silent auto sign-in attempt using Credential Manager (authorized accounts only).
 */
suspend fun attemptAutoSignIn(context: Context): FirebaseUser? {
    val current = Firebase.auth.currentUser
    if (current != null) return current
    val activity = context.findActivity() ?: return null
    val serverClientId = runCatching { context.getString(R.string.default_web_client_id) }.getOrNull()
        ?.takeIf { it.isNotBlank() } ?: return null

    return try {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(serverClientId)
            .setAutoSelectEnabled(true)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        val response = CredentialManager.create(activity).getCredential(activity, request)
        signInWithFirebaseFromCredential(response).getOrNull()
    } catch (e: CancellationException) {
        throw e
    } catch (_: NoCredentialException) {
        null
    } catch (_: GetCredentialCancellationException) {
        null
    } catch (_: GetCredentialException) {
        null
    } catch (_: Exception) {
        null
    }
}

/**
 * Interactive Google Sign-In button flow using GetSignInWithGoogleOption.
 */
suspend fun signInWithGoogleInteractive(context: Context): Result<FirebaseUser> {
    val activity = context.findActivity()
        ?: return Result.failure(IllegalStateException("Imeshindikana kufungua ukurasa wa Google Sign-In."))
    val serverClientId = runCatching { context.getString(R.string.default_web_client_id) }.getOrNull()
        ?.takeIf { it.isNotBlank() }
        ?: return Result.failure(IllegalStateException("Usanidi wa Google Sign-In haujakamilika."))

    return try {
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()
        val response = CredentialManager.create(activity).getCredential(activity, request)
        signInWithFirebaseFromCredential(response)
    } catch (e: GetCredentialCancellationException) {
        Result.failure(e)
    } catch (e: CancellationException) {
        throw e
    } catch (e: NoCredentialException) {
        Result.failure(IllegalStateException("Hakuna akaunti ya Google iliyopatikana kwenye simu hii."))
    } catch (e: GetCredentialException) {
        Result.failure(IllegalStateException("Hitilafu ya Google Sign-In: ${e.message ?: "Jaribu tena."}"))
    } catch (e: Exception) {
        Result.failure(e)
    }
}

private suspend fun signInWithFirebaseFromCredential(response: GetCredentialResponse): Result<FirebaseUser> {
    val credential = response.credential
    if (credential is CustomCredential &&
        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
        val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
        val firebaseCred = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
        val authResult = Firebase.auth.signInWithCredential(firebaseCred).await()
        val user = authResult.user
            ?: return Result.failure(IllegalStateException("Imeshindikana kuthibitisha akaunti ya Google."))
        return Result.success(user)
    }
    return Result.failure(IllegalStateException("Aina ya kitambulisho haikubaliki."))
}

/**
 * Signs out of Firebase Auth and clears Credential Manager state atomically.
 */
suspend fun signOutFirebaseAndCredentials(context: Context) {
    withContext(NonCancellable) {
        runCatching { Firebase.auth.signOut() }
        runCatching {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        }
    }
}

@Composable
fun GoogleSignInButton(
    isLoading: Boolean,
    useSwahili: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        enabled = !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("google_sign_in_btn"),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = Color(0xFF1F1F1F)
        ),
        border = BorderStroke(1.dp, CinemaGold.copy(alpha = 0.65f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = Color(0xFF1F1F1F)
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.AccountCircle,
                    contentDescription = "Google",
                    tint = Color(0xFF4285F4),
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when {
                    isLoading && useSwahili -> "Inakuunganisha..."
                    isLoading -> "Connecting..."
                    useSwahili -> "Ingia na Google"
                    else -> "Continue with Google"
                },
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color(0xFF1F1F1F),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
