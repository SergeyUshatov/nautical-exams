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
import com.sergius.core.domain.exam.SubjectWithStatistics
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.domain.ExamSubModeUi
import com.sergius.exam.domain.ExamSubjectStatisticsUi
import com.sergius.exam.presentation.model.ExamSubjectUi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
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

    private val _categories = ExamCategory.allCategories
    private val _subjects = mutableStateListOf<ExamSubject>()

    private val _subjectsStats = mutableStateListOf<SubjectWithStatistics>()
    val subjectsStats: List<SubjectWithStatistics> = _subjectsStats

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading
        .onStart {
            updateSubjects()
            updateSubjectsStats()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(2000), false)


//    init {
//        updateSubjects()
//    }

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

    private fun updateSubjects() {
        viewModelScope.launch {
            val subjects: List<ExamSubject> = if (selectedCategory == ExamCategory.PNB) {
                examRepository.getQuestionSubjects(ExamCategory.PER)
                    .toMutableList()
                    .filter {
                        ExamSubject.pnbSubjects()
                            .map { it.name }
                            .contains("PNB")
                    }
            } else {
                examRepository.getQuestionSubjects(selectedCategory)
            }
            _subjects.clear()
            _subjects.addAll(subjects)
        }
    }

    fun setSelectedSubject(subject: ExamSubject) {
        viewModelScope.launch {
            chosenSubject = subject.title
        }
    }

//    fun getSubjects(): List<ExamSubjectUi> {
//        return _subjects.map {
//            ExamSubjectUi(
//                subject = it,
//                onClick = { setSelectedSubject(it) }
//            )
//        }
//    }

    fun updateSubjectsStats(): List<SubjectWithStatistics> {
        viewModelScope.launch {
            _isLoading.value = true
            val statistics = if (selectedCategory == ExamCategory.PNB) {
                examRepository.getQuestionSubjectsWithStatistics(ExamCategory.PER)
                    .toMutableList()
                    .filter {
                        ExamSubject.pnbSubjects()
                            .map { it.title }
                            .contains(it.subject.title)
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
            ExamSubjectStatisticsUi(
                subjectWithStats = it,
                onClick = { setSelectedSubject(it.subject) }
            )
        }
    }
}