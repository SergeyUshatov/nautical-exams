package com.sergius.exam.presentation.exams_overview

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergius.core.domain.exam.Exam
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.SubjectWithStatistics
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.domain.ExamSubjectStatisticsUi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExamsOverviewViewModel(
    private val examRepository: ExamRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading
        .onStart {
            updateSubjectsStats()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(2000), false)

    var selectedCategory by mutableStateOf(ExamCategory.PER)
        private set

    private val _categories = ExamCategory.allCategories

    private val _subjectsStats = mutableStateListOf<SubjectWithStatistics>()
    val subjectsStats: List<SubjectWithStatistics> = _subjectsStats

    fun getCategoriesUi(): List<ExamCategoryUi> {
        return _categories.map {
            ExamCategoryUi(
                category = it,
                selected = it == selectedCategory,
                onClick = { setCurrentCategory(it) }
            )
        }
    }

    fun setCurrentCategory(category: ExamCategory) {
        viewModelScope.launch {
            selectedCategory = category
            updateSubjectsStats()
        }
    }

    fun updateSubjectsStats(): List<SubjectWithStatistics> {
        viewModelScope.launch {
            _isLoading.value = true
            val statistics = if (selectedCategory == ExamCategory.PNB) {
                examRepository.getQuestionSubjectsWithStatistics(ExamCategory.PER)
                    .toMutableList()
                    .filter {
                        ExamSubject.pnbSubjects()
                            .map { it.title }
                            .contains(it.subject)
                    }
                    .toList()
            } else {
                examRepository.getQuestionSubjectsWithStatistics(selectedCategory)
            }
            _subjectsStats.clear()
            _subjectsStats.addAll(statistics)
            _isLoading.value = false
        }

        return subjectsStats
    }

    fun getStatistics(): List<ExamSubjectStatisticsUi> {
        return subjectsStats.map {
            ExamSubjectStatisticsUi(subjectWithStats = it,)
        }
    }

    fun fetchQuestions(): Flow<List<Exam>> {
        viewModelScope.launch {
            examRepository.getQuestions()
        }
        return examRepository.getExams()
    }
}