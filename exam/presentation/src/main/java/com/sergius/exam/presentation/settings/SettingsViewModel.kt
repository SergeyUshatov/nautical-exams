package com.sergius.exam.presentation.settings

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.sergius.admob.data.IInterstitialAdManager
import com.sergius.auth.domain.AuthRepository
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.exam.presentation.ExamViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val authRepository: AuthRepository,
    examRepository: ExamRepository,
    appSettings: AppSettings,
    adMobManager: IInterstitialAdManager,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher),
) : ExamViewModel(
    examRepository = examRepository,
    appSettings = appSettings,
    adMobManager = adMobManager,
    dispatcher = dispatcher,
    coroutineScope = coroutineScope
) {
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
            incrementAppEngagement()
            incrementAdOpportunity()
            examRepository.syncQuestions()
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            incrementAppEngagement()
            incrementAdOpportunity()
            examRepository.resetProgress()
        }
    }

    fun signOut() {
        authRepository.signOut()
    }

    fun deleteAccount(onSuccess: () -> Unit, onError: (String) -> Unit) {
        authRepository.deleteAccount(onSuccess = onSuccess, onError = onError)
    }

    fun getSelectedCategory() {
        viewModelScope.launch {
            loadingStarted()
            _selectedCategory.value = appSettings.getSelectedCategory()
            loadingFinished()
        }
    }

    fun selectCategory(value: String) {
        viewModelScope.launch {
            incrementAppEngagement()
            incrementAdOpportunity()
            appSettings.saveSelectedCategory(ExamCategory.valueOf(value))
        }
    }

    fun getAppVersion(context: Context) = context
        .packageManager
        .getPackageInfo(context.packageName, 0)
        .versionName ?: "0.0.0"

}