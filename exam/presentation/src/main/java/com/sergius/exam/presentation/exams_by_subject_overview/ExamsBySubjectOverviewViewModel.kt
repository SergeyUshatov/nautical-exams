package com.sergius.exam.presentation.exams_by_subject_overview

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.core.domain.exam.SubjectWithStatistics
import kotlinx.coroutines.launch

class ExamsBySubjectOverviewViewModel(
    private val examRepository: ExamRepository
) : ViewModel() {
    var selectedCategory by mutableStateOf(ExamCategory.PER)
        private set

    var selectedSubMode by mutableStateOf(ExamSubMode.ALL_QUESTIONS)
        private set

    var chosenSubject by mutableStateOf("")
        private set

    private val _categories = mutableStateListOf<ExamCategory>()
    private val categories: List<ExamCategory> = _categories

    private val _subjectsStats = mutableStateListOf<SubjectWithStatistics>()
    val subjectsStats: List<SubjectWithStatistics> = _subjectsStats

    init {
        getCategories()
        updateSubjects()
    }

    fun setCurrentCategory(category: ExamCategory) {
        viewModelScope.launch {
            selectedCategory = category
        }
    }

    fun setCurrentSubMode(mode: ExamSubMode) {
        viewModelScope.launch {
            selectedSubMode = mode
        }
    }

    fun fetchCurrentCategorySubjects() {
        viewModelScope.launch {
            updateSubjects()
        }
    }

    fun getCategories(): List<ExamCategory> {
        viewModelScope.launch {
            examRepository.getExamsCategories().collect {
                _categories.clear()
                _categories.addAll(it)
            }
        }

        return categories
    }

    private fun updateSubjects(): List<SubjectWithStatistics> {
        viewModelScope.launch {
            val statistics = examRepository.getQuestionSubjectsWithStatistics(selectedCategory)
            _subjectsStats.clear()
            _subjectsStats.addAll(statistics)
        }

        return subjectsStats
    }

    fun setSelectedSubject(subject: String) {
        viewModelScope.launch {
            chosenSubject = subject
        }
    }
}