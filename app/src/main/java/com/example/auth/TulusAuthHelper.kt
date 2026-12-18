package com.example.auth

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.local.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface TulusAuthResult {
    data class Success(val user: FirebaseUser) : TulusAuthResult
    data class Error(val message: String) : TulusAuthResult
}

object TulusAuthHelper {

    private val USERNAME_REGEX = Regex("^[a-z0-9]([a-z0-9._-]*[a-z0-9])?$")

    fun normalizeUsername(raw: String): String =
        raw.trim().removePrefix("@").lowercase()

    fun isValidUsername(raw: String): Boolean {
        val key = normalizeUsername(raw)
        return key.length in 3..30 && USERNAME_REGEX.matches(key)
    }

    fun maskEmail(email: String): String {
        val trimmed = email.trim()
        val atIdx = trimmed.indexOf('@')
        if (atIdx <= 1) return trimmed
        val local = trimmed.substring(0, atIdx)
        val domain = trimmed.substring(atIdx)
        return "${local.first()}***${if (local.length > 2) local.last() else ""}$domain"
    }

    private fun firestore(context: Context): FirebaseFirestore =
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))

    fun authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
        val auth = Firebase.auth
        trySend(auth.currentUser)
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun createAccount(
        context: Context,
        username: String,
        email: String,
        password: String,
        language: AppLanguage
    ): TulusAuthResult {
        val ms = language == AppLanguage.MS
        val usernameKey = normalizeUsername(username)
        val trimmedEmail = email.trim()

        if (!isValidUsername(usernameKey)) {
            return TulusAuthResult.Error(
                if (ms) "Username mesti 3–30 aksara (huruf, nombor, '.', '_' atau '-' tanpa jarak)."
                else "Username must be 3–30 characters (letters, numbers, '.', '_', or '-' with no spaces)."
            )
        }
        if (trimmedEmail.isBlank() || !trimmedEmail.contains("@") || !trimmedEmail.contains(".")) {
            return TulusAuthResult.Error(
                if (ms) "Sila masukkan alamat emel / Gmail yang sah."
                else "Please enter a valid Email / Gmail address."
            )
        }
        if (password.length < 6) {
            return TulusAuthResult.Error(
                if (ms) "Kata laluan mesti sekurang-kurangnya 6 aksara."
                else "Password must be at least 6 characters."
            )
        }

        val db = firestore(context)

        // Check username availability first before creating Auth user
        try {
            val existing = db.collection("usernames").document(usernameKey).get().await()
            if (existing.exists()) {
                return TulusAuthResult.Error(
                    if (ms) "Username '$usernameKey' sudah digunakan. Sila pilih username lain."
                    else "Username '$usernameKey' is already taken. Please choose another."
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("TulusAuth", "Username availability check failed", e)
            return TulusAuthResult.Error(mapAuthError(e, language, isUsernameSignIn = false))
        }

        return try {
            val result = Firebase.auth.createUserWithEmailAndPassword(trimmedEmail, password).await()
            val user = result.user
            if (user != null) {
                runCatching {
                    val profileUpdates = userProfileChangeRequest {
                        this.displayName = usernameKey.take(30)
                    }
                    user.updateProfile(profileUpdates).await()
                }
                try {
                    db.collection("usernames")
                        .document(usernameKey)
                        .set(
                            mapOf(
                                "userId" to user.uid,
                                "username" to usernameKey,
                                "email" to trimmedEmail.take(160),
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                        .await()
                } catch (claimErr: CancellationException) {
                    throw claimErr
                } catch (claimErr: Exception) {
                    Log.w("TulusAuth", "Failed to claim username document, rolling back user", claimErr)
                    runCatching { user.delete().await() }
                    return TulusAuthResult.Error(
                        if (ms) "Username '$usernameKey' tidak dapat didaftarkan. Cuba username lain."
                        else "Could not register username '$usernameKey'. Please try another username."
                    )
                }
                TulusAuthResult.Success(user)
            } else {
                TulusAuthResult.Error(
                    if (ms) "Pendaftaran gagal. Sila cuba lagi."
                    else "Account creation failed. Please try again."
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("TulusAuth", "Create account failed", e)
            TulusAuthResult.Error(mapAuthError(e, language, isUsernameSignIn = false))
        }
    }

    suspend fun signInWithUsername(
        context: Context,
        usernameOrEmail: String,
        password: String,
        language: AppLanguage
    ): TulusAuthResult {
        val ms = language == AppLanguage.MS
        val rawInput = usernameOrEmail.trim()
        if (rawInput.isBlank()) {
            return TulusAuthResult.Error(
                if (ms) "Sila masukkan username anda."
                else "Please enter your username."
            )
        }
        if (password.isBlank()) {
            return TulusAuthResult.Error(
                if (ms) "Sila masukkan kata laluan anda."
                else "Please enter your password."
            )
        }

        val resolvedEmail: String = if (rawInput.contains("@")) {
            rawInput
        } else {
            val usernameKey = normalizeUsername(rawInput)
            if (!isValidUsername(usernameKey)) {
                return TulusAuthResult.Error(
                    if (ms) "Format username tidak sah."
                    else "Invalid username format."
                )
            }
            try {
                val snap = firestore(context).collection("usernames").document(usernameKey).get().await()
                if (!snap.exists()) {
                    return TulusAuthResult.Error(
                        if (ms) "Username '$usernameKey' tidak ditemui. Semak ejaan atau cipta akaun baharu."
                        else "Username '$usernameKey' not found. Check spelling or create a new account."
                    )
                }
                val emailFromDoc = snap.getString("email").orEmpty().trim()
                if (emailFromDoc.isBlank()) {
                    return TulusAuthResult.Error(
                        if (ms) "Maklumat akaun tidak lengkap. Sila hubungi sokongan."
                        else "Account lookup incomplete. Please try again."
                    )
                }
                emailFromDoc
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("TulusAuth", "Username lookup failed", e)
                return TulusAuthResult.Error(mapAuthError(e, language, isUsernameSignIn = true))
            }
        }

        return try {
            val result = Firebase.auth.signInWithEmailAndPassword(resolvedEmail, password).await()
            val user = result.user
            if (user != null) {
                TulusAuthResult.Success(user)
            } else {
                TulusAuthResult.Error(
                    if (ms) "Log masuk gagal. Sila cuba lagi."
                    else "Sign-in failed. Please try again."
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("TulusAuth", "Sign-in failed", e)
            TulusAuthResult.Error(mapAuthError(e, language, isUsernameSignIn = true))
        }
    }

    suspend fun sendPasswordReset(
        context: Context,
        usernameOrEmail: String,
        language: AppLanguage
    ): Result<String> {
        val ms = language == AppLanguage.MS
        val rawInput = usernameOrEmail.trim()
        if (rawInput.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    if (ms) "Masukkan username anda terlebih dahulu."
                    else "Enter your username first."
                )
            )
        }

        val resolvedEmail: String = if (rawInput.contains("@")) {
            rawInput
        } else {
            val usernameKey = normalizeUsername(rawInput)
            if (!isValidUsername(usernameKey)) {
                return Result.failure(
                    IllegalArgumentException(
                        if (ms) "Format username tidak sah."
                        else "Invalid username format."
                    )
                )
            }
            try {
                val snap = firestore(context).collection("usernames").document(usernameKey).get().await()
                if (!snap.exists()) {
                    return Result.failure(
                        IllegalStateException(
                            if (ms) "Username '$usernameKey' tidak ditemui."
                            else "Username '$usernameKey' not found."
                        )
                    )
                }
                snap.getString("email").orEmpty().trim()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                return Result.failure(IllegalStateException(mapAuthError(e, language, isUsernameSignIn = true)))
            }
        }

        return try {
            Firebase.auth.sendPasswordResetEmail(resolvedEmail).await()
            Result.success(maskEmail(resolvedEmail))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(mapAuthError(e, language, isUsernameSignIn = true)))
        }
    }

    suspend fun signOut() {
        withContext(NonCancellable) {
            Firebase.auth.signOut()
        }
    }

    private fun mapAuthError(e: Exception, language: AppLanguage, isUsernameSignIn: Boolean): String {
        val ms = language == AppLanguage.MS
        return when (e) {
            is FirebaseAuthWeakPasswordException ->
                if (ms) "Kata laluan terlalu lemah (minimum 6 aksara)." else "Password is too weak (minimum 6 characters)."
            is FirebaseAuthUserCollisionException ->
                if (ms) "Emel / Gmail ini sudah didaftarkan. Sila log masuk guna username anda." else "This Email / Gmail is already registered. Please sign in with your username."
            is FirebaseAuthInvalidUserException ->
                if (isUsernameSignIn) {
                    if (ms) "Akaun tidak ditemui." else "Account not found."
                } else {
                    if (ms) "Tiada akaun ditemui untuk emel ini." else "No account found for this email."
                }
            is FirebaseAuthInvalidCredentialsException ->
                if (isUsernameSignIn) {
                    if (ms) "Username atau kata laluan tidak sah." else "Invalid username or password."
                } else {
                    if (ms) "Emel atau kata laluan tidak sah." else "Invalid email or password."
                }
            is FirebaseNetworkException ->
                if (ms) "Tiada sambungan internet. Sambungkan internet untuk log masuk atau daftar." else "No internet connection. Connect to the internet to register or sign in."
            is FirebaseFirestoreException ->
                if (e.code == FirebaseFirestoreException.Code.UNAVAILABLE) {
                    if (ms) "Tiada sambungan internet untuk mengesahkan akaun." else "No internet connection to verify account."
                } else {
                    e.localizedMessage ?: (if (ms) "Pengesahan gagal." else "Authentication failed.")
                }
            is FirebaseAuthException -> {
                val code = e.errorCode
                if (code == "ERROR_OPERATION_NOT_ALLOWED" || code == "CONFIGURATION_NOT_FOUND" ||
                    e.message?.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) == true ||
                    e.message?.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) == true ||
                    e.message?.contains("operation is not allowed", ignoreCase = true) == true
                ) {
                    if (ms) "Sila aktifkan pembekal log masuk Email/Password di Firebase Console (Projek: gen-lang-client-0310230164 → Authentication → Sign-in method → Email/Password → Enable)."
                    else "Please enable the Email/Password provider in Firebase Console (Project: gen-lang-client-0310230164 → Authentication → Sign-in method → Email/Password → Enable)."
                } else {
                    e.localizedMessage ?: (if (ms) "Pengesahan gagal." else "Authentication failed.")
                }
            }
            else -> e.localizedMessage ?: (if (ms) "Pengesahan gagal." else "Authentication failed.")
        }
    }
}
