package com.sergius.exam.presentation.exams_by_subject_overview

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.SubjectWithStatistics
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.domain.ExamSubModeUi
import com.sergius.exam.domain.ExamSubjectStatisticsUi
import com.sergius.exam.presentation.model.textValue
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber

class ExamsBySubjectOverviewViewModel(
    private val examRepository: ExamRepository,
    private val appSettings: AppSettings,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher)
) : ViewModel() {
    var selectedCategory by mutableStateOf(ExamCategory.UNDEFINED)
        private set

    var selectedSubMode by mutableStateOf(ExamSubMode.ALL_QUESTIONS)
        private set

    var chosenSubject by mutableStateOf("")
        private set

    private val _subjects = mutableStateListOf<ExamSubject>()

    private val _subjectsStats = mutableStateListOf<SubjectWithStatistics>()
    val subjectsStats: List<SubjectWithStatistics> = _subjectsStats

    private val _isStarted = MutableStateFlow(false)
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading
        .onStart {
            updateSubjects()
            updateSubjectsStats()
        }
        .stateIn(coroutineScope, SharingStarted.WhileSubscribed(100), false)

    fun start() {
        coroutineScope.launch(dispatcher) {
            if (!_isStarted.value) {
                Timber.e("Started by subject overview with mode")
                _isStarted.value = true
                _isLoading.value = true
            }
        }
    }

    fun getCategoryUi(): ExamCategoryUi {
        return ExamCategoryUi(
            category = selectedCategory,
            selected = true
        )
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

    fun setCurrentSubMode(mode: ExamSubMode) {
        coroutineScope.launch(dispatcher) {
            selectedSubMode = mode
        }
    }

    fun fetchCurrentCategorySubjects() {
        coroutineScope.launch(dispatcher) {
            updateSubjects()
        }
    }

    private fun updateSubjects() {
        coroutineScope.launch(dispatcher) {
            _isLoading.value = true
            selectedCategory = appSettings.getSelectedCategory()
            val subjects: List<ExamSubject> = when (selectedCategory) {
                ExamCategory.PNB -> ExamSubject.pnbSubjects()
                ExamCategory.PER -> ExamSubject.perSubjects()
                ExamCategory.PER_Reducido -> ExamSubject.perReducedSubjects()
                ExamCategory.PY -> ExamSubject.pySubjects()
                ExamCategory.CY -> ExamSubject.cySubjects()
                else -> emptyList()
            }
            _subjects.clear()
            _subjects.addAll(subjects)
            updateSubjectsStats()
            _isLoading.value = false
        }
    }

    fun setSelectedSubject(subject: ExamSubject) {
        coroutineScope.launch(dispatcher) {
            chosenSubject = subject.title
        }
    }

    private fun updateSubjectsStats(): List<SubjectWithStatistics> {
        coroutineScope.launch(dispatcher) {
            _isLoading.value = true
            val userId = appSettings.getCurrentUserId()
            val statistics = if (selectedCategory == ExamCategory.PNB) {
                val pnbStats = examRepository.getQuestionSubjectsWithStatistics(ExamCategory.PNB, userId)
                val perStats = examRepository.getQuestionSubjectsWithStatistics(ExamCategory.PER, userId)

                pnbStats.toMutableList().addAll(perStats)
                pnbStats
                    .distinct()
                    .filter {
                        ExamSubject.pnbSubjects()
                            .map { it.title }
                            .contains(it.subject.title)
                    }
            } else if (selectedCategory == ExamCategory.PER_Reducido) {
                examRepository.getQuestionSubjectsWithStatistics(ExamCategory.PER, userId)
                    .toMutableList()
                    .filter {
                        ExamSubject.perReducedSubjects()
                            .map { it.title }
                            .contains(it.subject.title)
                    }
            }
            else {
                examRepository.getQuestionSubjectsWithStatistics(selectedCategory, userId)
            }

            _subjectsStats.clear()
            _subjectsStats.addAll(statistics.sortedBy { it.subject.order })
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