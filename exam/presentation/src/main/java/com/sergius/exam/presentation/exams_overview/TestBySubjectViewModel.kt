package com.sergius.exam.presentation.exams_overview

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class TestBySubjectViewModel(
    private val examRepository: ExamRepository
) : ViewModel() {
    var selectedCategory by mutableStateOf(ExamCategory.PNB)
        private set

    private val _categories = mutableStateListOf<ExamCategory>()
    val categories: List<ExamCategory> = _categories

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

    fun getCategories() {
        viewModelScope.launch {
            examRepository.getExamsCategories().collect {
                _categories.clear()
                _categories.addAll(it)
            }
        }
    }

    private fun updateSubjects() {
        viewModelScope.launch {
            val questionSubjects = examRepository.getQuestionSubjects(selectedCategory)
            _subjects.clear()
            _subjects.addAll(questionSubjects.first())
        }
    }
}