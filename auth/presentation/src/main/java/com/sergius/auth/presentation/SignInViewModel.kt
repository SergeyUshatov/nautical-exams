package com.sergius.auth.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import com.sergius.auth.domain.AuthRepository
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SignInViewModel(
    private val authRepository: AuthRepository,
    private val appSettings: AppSettings,
    private val examRepo: ExamRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher)
) : ViewModel() {

    private val _loggedIn = MutableStateFlow(false)
    fun isLoggedIn(): StateFlow<Boolean> {
        _loggedIn.value = authRepository.isLoggedIn()
        return _loggedIn.asStateFlow()
    }

    fun signInWithGoogle(clientId: String, context: Context) {
        if (authRepository.isLoggedIn()) {
            _loggedIn.value = authRepository.isLoggedIn()
            return
        }
        authRepository.signInWithGoogle(
            clientId = clientId,
            activityContext = context,
            onSignInSuccess = {
                coroutineScope.launch(dispatcher) {
                    val userId = authRepository.getCurrentUserId() ?: ""
                    appSettings.saveCurrentUserId(userId)
                    examRepo.syncQuestions()
                }
                _loggedIn.value = authRepository.isLoggedIn()
            }
        )
    }
}