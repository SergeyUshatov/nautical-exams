package com.sergius.nautical.exams

import androidx.lifecycle.ViewModel
import com.sergius.auth.domain.AuthRepository

class MainViewModel(
    private val authRepository: AuthRepository
): ViewModel() {
    fun isLoggedIn(): Boolean {
        return authRepository.isLoggedIn()
    }

}