package com.sergius.auth.domain


interface AuthRepository {
    fun isLoggedIn(): Boolean
    fun signInWithGoogle(clientId: String, activityContext: Any, onSignInSuccess: () -> Unit = {})
    fun signOut()
    fun getCurrentUserId(): String?
}