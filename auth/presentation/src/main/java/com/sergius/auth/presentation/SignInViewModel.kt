package com.sergius.auth.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergius.auth.domain.AuthRepository
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.exam.ExamRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class SignInViewModel(
    private val authRepository: AuthRepository,
    private val appSettings: AppSettings,
    private val examRepo: ExamRepository,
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
                viewModelScope.launch {
                    val userId = authRepository.getCurrentUserId() ?: ""
                    appSettings.saveCurrentUserId(userId)
                    examRepo.syncQuestions()
                }
                _loggedIn.value = true
            }
        )
    }
}