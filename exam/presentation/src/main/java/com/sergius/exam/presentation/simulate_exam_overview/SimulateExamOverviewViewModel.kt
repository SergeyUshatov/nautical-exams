package com.sergius.exam.presentation.simulate_exam_overview

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamHistory
import com.sergius.core.domain.exam.ExamRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SimulateExamOverviewViewModel(
    private val examRepository: ExamRepository
): ViewModel() {
    var selectedCategory by mutableStateOf(ExamCategory.PER)
        private set

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading
        .onStart {
            getExamsHistory()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(2000), false)

    private val _categories = ExamCategory.allCategories
    val categories: List<ExamCategory> = _categories

    private val _history = mutableStateListOf<ExamHistory>()
    val history: List<ExamHistory> = _history

    fun setCurrentCategory(category: ExamCategory) {
        viewModelScope.launch {
            selectedCategory = category
        }
    }

    fun getExamsHistory() {
        viewModelScope.launch {
            _isLoading.value = true
            val history: List<ExamHistory> = examRepository.getExamsHistory(selectedCategory)
            _history.clear()
            _history.addAll(history)
            _isLoading.value = false
        }
    }
}