package com.sergius.exam.presentation.exams_overview

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamSubject
import kotlinx.coroutines.launch

class TestBySubjectViewModel: ViewModel() {
    var selectedCategory by mutableStateOf(ExamCategory.PNB)
        private set

    fun getSubjects(): List<ExamSubject> {
        return when (selectedCategory) {
            ExamCategory.PNB -> ExamSubject.pnbSubjects()
            ExamCategory.PER -> ExamSubject.perSubjects()
            ExamCategory.PY -> ExamSubject.pySubjects()
            ExamCategory.CY -> ExamSubject.cySubjects()
        }
    }

    fun updateSelectedCategory(category: ExamCategory) {
        viewModelScope.launch {
            selectedCategory = category
        }
    }
}