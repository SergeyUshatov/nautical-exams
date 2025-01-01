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
import com.sergius.exam.presentation.exams_overview.util.BottomNavigationAction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class ExamsOverviewViewModel(
    private val examRepository: ExamRepository
) : ViewModel() {
    var selectedCategory by mutableStateOf(ExamCategory.PER)
        private set

    private val _categories = mutableStateListOf<ExamCategory>()

    private val _subjectsStats = mutableStateListOf<SubjectWithStatistics>()
    val subjectsStats: List<SubjectWithStatistics> = _subjectsStats

    init {
        initCategories()
        updateSubjects()
    }

    private fun initCategories() {
        viewModelScope.launch {
            _categories.addAll(listOf(ExamCategory.PNB, ExamCategory.PER, ExamCategory.PY, ExamCategory.CY))
        }
    }

    fun onAction(action: BottomNavigationAction) {

    }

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
            updateSubjects()
        }
    }

    private fun updateSubjects(): List<SubjectWithStatistics> {
        viewModelScope.launch {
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
        }

        return subjectsStats
    }

    fun getStatistics(): List<ExamSubjectStatisticsUi> {
        return subjectsStats.map {
            ExamSubjectStatisticsUi(
                subjectWithStats = it,
            )
        }
    }

    fun fetchQuestions(): Flow<List<Exam>> {
        viewModelScope.launch {
            examRepository.getQuestions()
        }
        return examRepository.getExams()
    }
}