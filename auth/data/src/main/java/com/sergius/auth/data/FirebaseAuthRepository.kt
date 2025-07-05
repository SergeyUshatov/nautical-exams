package com.sergius.auth.data

import android.app.Activity
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.sergius.auth.domain.AuthRepository
import com.sergius.core.domain.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import timber.log.Timber
import java.security.MessageDigest
import java.util.UUID

class FirebaseAuthRepository(
    private val appSettings: AppSettings,
    private val firebaseAuth: FirebaseAuth,
    private val credentialManager: CredentialManager,
    private val applicationScope: CoroutineScope
) : AuthRepository {

    init {
        if (BuildConfig.USE_EMULATOR) {
            firebaseAuth.useEmulator(BuildConfig.AUTH_EMULATOR_HOST, BuildConfig.AUTH_EMULATOR_PORT)
        }
    }

    /**
     * Checks if a user is currently logged in.
     *
     * This function determines if a user is authenticated with Firebase by checking if a current user
     * object exists.
     *
     * @return `true` if a user is logged in, `false` otherwise.
     */
    override fun isLoggedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }

    override fun getCurrentUserId(): String? {
        return firebaseAuth.currentUser?.uid
    }

    override fun signInWithGoogle(
        clientId: String,
        activityContext: Any,
        onSignInSuccess: () -> Unit,
        onFailure: (String) -> Unit,
        onCancel: (String) -> Unit,
    ) {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(clientId)
            .setNonce(getNonce())
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val context = activityContext as Activity
        applicationScope.launch {
            try {
                val result = credentialManager.getCredential(
                    context = context,
                    request = request
                )
                val googleIdToken = GoogleIdTokenCredential
                    .createFrom(result.credential.data)
                    .idToken

                val firebaseCred = GoogleAuthProvider.getCredential(googleIdToken, null)
                firebaseAuth.signInWithCredential(firebaseCred)
                    .addOnFailureListener {
                        onFailure(context.getString(R.string.firebase_sign_in_failed))
                        Timber.e(context.getString(R.string.firebase_sign_in_failed))
                    }
                    .addOnCanceledListener {
                        onCancel(context.getString(R.string.firebase_sign_in_cancelled))
                        Timber.w(context.getString(R.string.firebase_sign_in_cancelled))
                    }
                    .addOnCompleteListener { task ->
                        Timber.d(context.getString(R.string.firebase_sign_in_completed))
                        if (task.isSuccessful) {
                            onSignInSuccess()
                            Timber.d(context.getString(R.string.firebase_sign_in_successful))
                        }
                    }.await()
            } catch (e: GetCredentialException) {
                Timber.e(e.message!!)
            } catch (e: GoogleIdTokenParsingException) {
                Timber.e(e, context.getString(R.string.received_an_invalid_google_id_token_response))
            } catch (e: Exception) {
                Timber.e(e, context.getString(R.string.unknown_error_occurred))
            }
        }
    }

    override fun signOut() {
        applicationScope.launch {
            firebaseAuth.signOut()
            appSettings.clearCurrentUserId()
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
            Timber.d("User signed out")
        }
    }


    override fun deleteAccount(onSuccess: () -> Unit, onError: (String) -> Unit) {
        applicationScope.launch {
            val user = firebaseAuth.currentUser
            if (user == null) {
                val errorMessage = "User not logged in."
                Timber.w(errorMessage)
                onError(errorMessage)
                return@launch
            }

            user.delete()
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Timber.d("User account deleted.")
                        signOut()
                        onSuccess()
                    } else {
                        val errorMessage = task.exception?.localizedMessage ?: "Failed to delete account."
                        Timber.e(task.exception)
                        onError(errorMessage)
                    }
                }
        }
    }

    private fun getNonce(): String {
        val rawNonce = UUID.randomUUID().toString()
        val bytes = rawNonce.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }
}