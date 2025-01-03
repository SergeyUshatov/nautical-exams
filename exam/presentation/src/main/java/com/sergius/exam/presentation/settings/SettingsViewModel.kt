package com.sergius.exam.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamResultId
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val examRepository: ExamRepository,
): ViewModel() {
    fun syncQuestions() {
        viewModelScope.launch {
            examRepository.getQuestions()
        }
    }

    fun getExamResult(resultId: ExamResultId) {
        viewModelScope.launch {
            val examResult = examRepository.getExamResult(resultId)
            println(examResult)
        }
    }
}