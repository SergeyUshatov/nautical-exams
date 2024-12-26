package com.sergius.exam.presentation.exams_overview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergius.core.domain.exam.Exam
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.exam.presentation.exams_overview.util.BottomNavigationAction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class ExamsOverviewViewModel(
    private val examRepository: ExamRepository
): ViewModel() {
    fun onAction(action: BottomNavigationAction) {

    }

    fun fetchQuestions(): Flow<List<Exam>> {
        viewModelScope.launch {
            examRepository.getQuestions()
        }
        return examRepository.getExams()
    }
}