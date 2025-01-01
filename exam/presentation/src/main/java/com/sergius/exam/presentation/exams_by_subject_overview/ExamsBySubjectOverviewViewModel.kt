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
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.domain.ExamSubModeUi
import com.sergius.exam.domain.ExamSubjectUi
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
    private val _subjects = mutableStateListOf<ExamSubject>()


    init {
        initCategories()
        updateSubjects()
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

    fun getSubModes(): List<ExamSubModeUi> {
        return ExamSubMode.entries.map {
            ExamSubModeUi(
                mode = it,
                selected = it == selectedSubMode,
                onClick = { setCurrentSubMode(it) }
            )
        }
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

    private fun initCategories() {
        viewModelScope.launch {
            _categories.addAll(listOf(ExamCategory.PNB, ExamCategory.PER, ExamCategory.PY, ExamCategory.CY))
        }
    }

    private fun updateSubjects() {
        viewModelScope.launch {
            val subjects = if (selectedCategory == ExamCategory.PNB) {
                examRepository.getQuestionSubjects(ExamCategory.PER)
                    .toMutableList()
                    .filter { ExamSubject.pnbSubjects()
                        .map { it.title }
                        .contains(it)
                    }
            } else {
                examRepository.getQuestionSubjects(selectedCategory)
            }
            val map = subjects.map { subject -> ExamSubject.entries.find { it.title == subject }!! }
            _subjects.clear()
            _subjects.addAll(map)
        }
    }

    fun setSelectedSubject(subject: ExamSubject) {
        viewModelScope.launch {
            chosenSubject = subject.title
        }
    }

    fun getSubjects(): List<ExamSubjectUi> {
        return _subjects.map {
            ExamSubjectUi(
                subject = it,
                onClick = { setSelectedSubject(it) }
            )
        }
    }
}