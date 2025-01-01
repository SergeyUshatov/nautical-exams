package com.sergius.exam.presentation.simulate_exam_overview

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import kotlinx.coroutines.launch

class SimulateExamOverviewViewModel: ViewModel() {
    var selectedCategory by mutableStateOf(ExamCategory.PER)
        private set

    private val _categories = ExamCategory.allCategories
    val categories: List<ExamCategory> = _categories

    fun setCurrentCategory(category: ExamCategory) {
        viewModelScope.launch {
            selectedCategory = category
        }
    }
}