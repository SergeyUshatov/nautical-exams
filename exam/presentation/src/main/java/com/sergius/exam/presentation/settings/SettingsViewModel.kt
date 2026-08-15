package com.sergius.exam.presentation.settings

import android.content.Context
import com.sergius.admob.data.IAdManager
import com.sergius.auth.domain.AuthRepository
import com.sergius.core.data.settings.LegalDocumentHandler
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.document.DocumentType
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.exam.presentation.ExamViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val authRepository: AuthRepository,
    private val legalDocumentHandler: LegalDocumentHandler,
    examRepository: ExamRepository,
    appSettings: AppSettings,
    adMobManager: IAdManager,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher),
) : ExamViewModel(
    examRepository = examRepository,
    appSettings = appSettings,
    adMobManager = adMobManager,
    dispatcher = dispatcher,
    coroutineScope = coroutineScope
) {
    private val _state = MutableStateFlow(SettingsState())
    val state = _state
        .onStart {
            val selectedCategory = appSettings.getSelectedCategory()
            val isPremium = appSettings.isPremiumUser()
            _state.update {
                it.copy(
                    selectedCategory = selectedCategory,
                    isPremiumUser = isPremium,
                    isLoading = false
                )
            }
        }
        .stateIn(
            scope = coroutineScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SettingsState(isLoading = true)
        )

    fun syncQuestions() {
        coroutineScope.launch {
            incrementAppEngagement()
            incrementAdOpportunity()
            examRepository.syncQuestions()
        }
    }

    fun resetProgress() {
        coroutineScope.launch {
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

    fun selectCategory(value: String) {
        coroutineScope.launch {
            incrementAppEngagement()
            incrementAdOpportunity()
            val examCategory = ExamCategory.valueOf(value)
            appSettings.saveSelectedCategory(examCategory)
            _state.update {
                it.copy(selectedCategory = examCategory)
            }
        }
    }

    fun getAppVersion(context: Context) = context
        .packageManager
        .getPackageInfo(context.packageName, 0)
        .versionName ?: "0.0.0"

    fun showLegalDocument(documentType: DocumentType) {
        when (documentType) {
            DocumentType.TERMS_AND_CONDITIONS -> legalDocumentHandler.openDocument("https://github.com/SergeyUshatov/nauticalexams.github.io/blob/main/terms-and-conditions.md")
            DocumentType.PRIVACY_POLICY -> legalDocumentHandler.openDocument("https://github.com/SergeyUshatov/nauticalexams.github.io/blob/main/privacy-policy.md")
            else -> {}
        }
    }

}