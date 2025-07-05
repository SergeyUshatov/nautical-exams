package com.sergius.auth.domain


interface AuthRepository {
    fun isLoggedIn(): Boolean
    fun signInWithGoogle(clientId: String,
                         activityContext: Any,
                         onSignInSuccess: () -> Unit = {},
                         onFailure: (String) -> Unit = {},
                         onCancel: (String) -> Unit = {},
    )
    fun signOut()
    fun deleteAccount(onSuccess: () -> Unit, onError: (String) -> Unit)
    fun getCurrentUserId(): String?
}