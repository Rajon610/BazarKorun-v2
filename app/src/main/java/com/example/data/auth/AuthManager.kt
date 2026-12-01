package com.example.data.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import java.security.MessageDigest
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.auth.OAuthProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (FirebaseApp.getApps(context).isEmpty()) {
        onUnauthenticated()
        return
    }
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    if (clientId.isBlank()) {
        onUnauthenticated()
        return
    }
    // Silent session restore: first try only accounts already authorized
    // for this app, then (when the device has no authorized account, e.g.
    // the user signed in through the browser OAuth flow) any Google
    // account on the device. A failure here never signs anyone out — the
    // user simply stays on the guest screen until they sign in again.
    scope.launch {
        val token = tryRestoreGoogleIdToken(context, credentialManager, clientId)
        if (token == null) {
            onUnauthenticated()
            return@launch
        }
        runCatching {
            Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
        }.onSuccess { onAuthSuccess() }.onFailure { onUnauthenticated() }
    }
}

/**
 * Returns a Google ID token that can restore the Firebase session, or
 * null when no usable credential exists. Never throws for credential
 * problems: a missing credential is not an error, just "not signed in".
 */
private suspend fun tryRestoreGoogleIdToken(
    context: Context,
    credentialManager: CredentialManager,
    clientId: String
): String? {
    val filtered = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val unfiltered = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    for (option in listOf(filtered, unfiltered)) {
        try {
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build()
            val cred = credentialManager.getCredential(context, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                return GoogleIdTokenCredential.createFrom(cred.data).idToken
            }
            return null
        } catch (_: NoCredentialException) {
            // No credential for this filter — try the next one.
            continue
        } catch (_: Exception) {
            return null
        }
    }
    return null
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("এই মুহূর্তে লগইন সেবা চালু করা যায়নি, অনুগ্রহ করে পরে চেষ্টা করুন")
        return
    }
    if (FirebaseApp.getApps(context).isEmpty()) {
        try {
            FirebaseApp.initializeApp(context)
        } catch (_: Exception) {
        }
    }
    if (FirebaseApp.getApps(context).isEmpty() || clientId.isBlank()) {
        onAuthError("এই APK-তে google-services.json যুক্ত নেই—তাই Google লগইন চালু হয়নি। GitHub Secret-এ GOOGLE_SERVICES_JSON যোগ করে পুনরায় বিল্ড করুন।")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val activityContext = context.findActivity()
                ?: throw IllegalStateException("Activity context required for Google Sign-In")
            val cred = credentialManager.getCredential(activityContext, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("অপ্রত্যাশিত ক্রেডেনশিয়াল টাইপ")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: NoCredentialException) {
            Log.w("Auth", "No Google credentials found on device: ${e.message}", e)
            onAuthError("এই ফোনে সরাসরি Google অ্যাকাউন্ট পাওয়া যায়নি—'ব্রাউজার দিয়ে সহজ এডমিন লগইন' বাটনটি চাপুন।")
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            val msg = e.localizedMessage.orEmpty()
            val friendly = when {
                msg.contains("certificate hash", ignoreCase = true) ||
                    msg.contains("17093") ||
                    msg.contains("INVALID_CERT_HASH", ignoreCase = true) -> {
                    "এই APK-এর SHA-1 কী Firebase Console-এ যুক্ত নেই। নিচের জেনারেটেড SHA-1 কপি করে Firebase-এ Save করুন অথবা ব্রাউজার দিয়ে লগইন করুন।"
                }
                msg.contains("not configured", ignoreCase = true) ||
                    msg.contains("provider", ignoreCase = true) ||
                    msg.contains("unsupported", ignoreCase = true) -> {
                    "১-ট্যাপ Google সেবা এই ফোনে প্রস্তুত নয়—নিচের 'ব্রাউজার দিয়ে Merchant লগইন' বাটনটি চাপুন।"
                }
                else -> msg.ifBlank { "লগইন সম্পন্ন হয়নি, নিচের ব্রাউজার লগইন চেষ্টা করুন" }
            }
            onAuthError(friendly)
        }
    }
}

fun onGoogleWebOAuthClicked(
    context: Context,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope
) {
    if (FirebaseApp.getApps(context).isEmpty()) {
        try {
            FirebaseApp.initializeApp(context)
        } catch (_: Exception) {
        }
    }
    if (FirebaseApp.getApps(context).isEmpty()) {
        onAuthError("এই APK-তে google-services.json যুক্ত নেই—তাই Google লগইন চালু হয়নি।")
        return
    }
    val activityContext = context.findActivity()
    if (activityContext == null) {
        onAuthError("লগইন স্ক্রিন পাওয়া যায়নি, আবার চেষ্টা করুন")
        return
    }

    scope.launch {
        try {
            val auth = Firebase.auth
            val pending = auth.pendingAuthResult
            if (pending != null) {
                val resumed = try {
                    pending.await()
                    auth.currentUser != null
                } catch (_: Exception) {
                    false
                }
                if (resumed) {
                    onAuthSuccess()
                    return@launch
                }
            }
            val provider = OAuthProvider.newBuilder("google.com")
                .addCustomParameter("prompt", "select_account")
                .build()
            auth.startActivityForSignInWithProvider(activityContext, provider).await()
            onAuthSuccess()
        } catch (e: Exception) {
            Log.e("Auth", "Google Web OAuth failed", e)
            val raw = e.localizedMessage.orEmpty()
            val friendly = when {
                raw.contains("certificate hash", ignoreCase = true) ||
                    raw.contains("17093") ||
                    raw.contains("INVALID_CERT_HASH", ignoreCase = true) -> {
                    "এই APK-এর SHA-1 কী Firebase Console-এ যুক্ত নেই। নিচের বাটন থেকে SHA-1 কপি করে Firebase-এ Save করে আবার চেষ্টা করুন।"
                }
                raw.contains("canceled", ignoreCase = true) ||
                    raw.contains("cancelled", ignoreCase = true) -> {
                    "লগইন বাতিল করা হয়েছে, আবার চেষ্টা করুন।"
                }
                else -> raw.ifBlank { "ব্রাউজার Google লগইন সম্পন্ন হয়নি, আবার চেষ্টা করুন" }
            }
            onAuthError(friendly)
        }
    }
}

suspend fun resumePendingGoogleOAuthIfAny(auth: FirebaseAuth) {
    try {
        auth.pendingAuthResult?.await()
    } catch (e: Exception) {
        Log.w("Auth", "Pending OAuth sign-in failed: ${e.message}", e)
    }
}

data class ApkFingerprints(
    val packageName: String,
    val sha1: String,
    val sha256: String
)

@Suppress("DEPRECATION")
fun getInstalledApkFingerprints(context: Context): ApkFingerprints? {
    return try {
        val pm = context.packageManager
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            val signingInfo = info.signingInfo ?: return null
            if (signingInfo.hasMultipleSigners()) {
                signingInfo.apkContentsSigners
            } else {
                signingInfo.apkContentsSigners?.takeIf { it.isNotEmpty() }
                    ?: signingInfo.signingCertificateHistory
            }
        } else {
            val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
            info.signatures
        }
        val certBytes = signatures?.firstOrNull()?.toByteArray() ?: return null
        val sha1 = MessageDigest.getInstance("SHA-1").digest(certBytes)
            .joinToString(":") { "%02X".format(it) }
        val sha256 = MessageDigest.getInstance("SHA-256").digest(certBytes)
            .joinToString(":") { "%02X".format(it) }
        ApkFingerprints(
            packageName = context.packageName,
            sha1 = sha1,
            sha256 = sha256
        )
    } catch (e: Exception) {
        Log.w("Auth", "Failed to read installed APK fingerprints: ${e.message}")
        null
    }
}

fun getInstalledApkSha1(context: Context): String? =
    getInstalledApkFingerprints(context)?.sha1

fun getInstalledApkSha256(context: Context): String? =
    getInstalledApkFingerprints(context)?.sha256

fun convertBengaliDigitsToAscii(raw: String): String {
    val sb = StringBuilder(raw.length)
    for (ch in raw) {
        when (ch) {
            in '০'..'৯' -> sb.append(('0'.code + (ch.code - '০'.code)).toChar())
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}

fun normalizeBdPhoneNumber(raw: String): String {
    val cleaned = convertBengaliDigitsToAscii(raw)
        .trim()
        .replace(" ", "")
        .replace("-", "")
    return when {
        cleaned.startsWith("+") -> cleaned
        cleaned.startsWith("880") && cleaned.length >= 13 -> "+$cleaned"
        cleaned.startsWith("01") && cleaned.length == 11 -> "+88$cleaned"
        else -> cleaned
    }
}

/**
 * Signs the user out. Call ONLY from an explicit user action: the profile
 * "Sign Out" button (after confirmation) or switching to a different
 * account. NEVER call this from an error handler — a Firestore permission
 * error, a failed snapshot listener or a failed sign-in attempt must never
 * log the user out. Firebase Auth persistence keeps the session across
 * restarts; only the user's own sign-out ends it.
 */
fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                try {
                    Firebase.auth.signOut()
                } catch (_: Exception) {
                }
                onSignOutComplete()
            }
        }
    }
}

@Composable
fun GoogleSignInButton(
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Google দিয়ে লগইন / সাইনআপ করুন"
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }

    Button(
        onClick = {
            isLoading = true
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isLoading = false
                    onAuthError(msg)
                },
                scope = scope,
                onAuthCancelled = {
                    isLoading = false
                    onAuthError("Google সাইন-ইন সম্পন্ন হয়নি। বাতিল করা হয়েছে অথবা এই APK-এর SHA-1 কী Firebase-এ যুক্ত নেই।")
                }
            )
        },
        enabled = !isLoading,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("google_sign_in_button")
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.5.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Login,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
