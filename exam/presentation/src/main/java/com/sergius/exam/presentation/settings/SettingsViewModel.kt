package com.sergius.exam.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergius.auth.domain.AuthRepository
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val examRepository: ExamRepository,
    private val authRepository: AuthRepository,
    private val dataStoreSettings: AppSettings
) : ViewModel() {
    private var _selectedCategory = MutableStateFlow(ExamCategory.UNDEFINED)
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading
        .onStart {
            getSelectedCategory()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(2000), false)

    private fun loadingFinished() {
        _isLoading.value = false
    }

    private fun loadingStarted() {
        _isLoading.value = true
    }

    fun syncQuestions() {
        viewModelScope.launch {
            examRepository.syncQuestions()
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

    fun getSelectedCategory() {
        viewModelScope.launch {
            loadingStarted()
            _selectedCategory.value = dataStoreSettings.getSelectedCategory()
            loadingFinished()
        }
    }

    fun selectCategory(value: String) {
        viewModelScope.launch {
            dataStoreSettings.saveSelectedCategory(ExamCategory.valueOf(value))
        }
    }
}