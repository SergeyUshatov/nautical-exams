package com.sergius.exam.presentation.simulate_exam_overview

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamHistory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.domain.ExamHistoryUI
import com.sergius.exam.presentation.mappers.toExamHistoryUI
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SimulateExamOverviewViewModel(
    private val examRepository: ExamRepository,
    private val dataStoreSettings: AppSettings
): ViewModel() {
    var selectedCategory by mutableStateOf(ExamCategory.UNDEFINED)
        private set

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading
        .onStart {
            loadExamsHistory()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(2000), false)

    fun getCategoryUi(): ExamCategoryUi {
        return ExamCategoryUi(
            category = selectedCategory,
            selected = true
        )
    }

    private val _history = mutableStateListOf<ExamHistory>()
    private val history: List<ExamHistory> = _history

    fun loadExamsHistory() {
        viewModelScope.launch {
            _isLoading.value = true
            selectedCategory = dataStoreSettings.getSelectedCategory()
            val history = examRepository.getExamsHistory(selectedCategory)
            _history.clear()
            _history.addAll(history)
            _isLoading.value = false
        }
    }

    fun getExamsHistory(onOpenResultClick: (String) -> Unit): List<ExamHistoryUI> {
        return history.map {
            it.toExamHistoryUI().copy(
                onClick = { onOpenResultClick(it.id) }
            )
        }
    }
}