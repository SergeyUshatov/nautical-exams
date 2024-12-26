package com.sergius.exam.presentation.exams_by_subject_overview

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import kotlinx.coroutines.launch

class ExamsBySubjectOverviewViewModel(
    private val examRepository: ExamRepository
) : ViewModel() {
    var selectedCategory by mutableStateOf(ExamCategory.PNB)
        private set

    var chosenSubject by mutableStateOf("")
        private set

    private val _categories = mutableStateListOf<ExamCategory>()
    private val categories: List<ExamCategory> = _categories

    private val _subjects = mutableStateListOf<String>()
    val subjects: List<String> = _subjects

    init {
        getCategories()
        updateSubjects()
    }

    fun setCurrentCategory(category: ExamCategory) {
        viewModelScope.launch {
            selectedCategory = category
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

    private fun updateSubjects(): List<String> {
        viewModelScope.launch {
            examRepository.getQuestionSubjects(selectedCategory).collect {
                _subjects.clear()
                _subjects.addAll(it)
            }
        }

        return subjects
    }

    fun setSelectedSubject(subject: String) {
        viewModelScope.launch {
            chosenSubject = subject
        }
    }
}