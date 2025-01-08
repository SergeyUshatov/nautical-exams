package com.sergius.exam.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergius.auth.domain.AuthRepository
import com.sergius.core.domain.exam.ExamRepository
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val examRepository: ExamRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    fun syncQuestions() {
        viewModelScope.launch {
            examRepository.getQuestions()
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            examRepository.resetProgress()
        }
    }

    fun signOut() {
        authRepository.signOut()
    }
}