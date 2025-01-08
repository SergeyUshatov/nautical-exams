package com.sergius.auth.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import com.sergius.auth.domain.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow

class SignInViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _loggedIn = MutableStateFlow(false)
    val loggedIn = _loggedIn

    fun signInWithGoogle(clientId: String, context: Context) {
        if (authRepository.isLoggedIn()) {
            _loggedIn.value = true
            return
        }
        authRepository.signInWithGoogle(
            clientId = clientId,
            activityContext = context,
            onSignInSuccess = {
                _loggedIn.value = true
            }
        )
    }
}