package com.sergius.exam.presentation.exams_by_subject_overview

import android.Manifest
import android.content.Context
import androidx.annotation.RequiresPermission
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.android.gms.ads.AdView
import com.sergius.admob.data.AdMobManager
import com.sergius.admob.data.randomDelay
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamCategorySubjects
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.SubjectWithStatistics
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.domain.ExamSubModeUi
import com.sergius.exam.domain.ExamSubjectStatisticsUi
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber
import kotlin.random.Random

class ExamsBySubjectOverviewViewModel(
    private val examRepository: ExamRepository,
    private val appSettings: AppSettings,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher),
    private val adMobManager: AdMobManager
) : ViewModel() {
    var selectedCategory by mutableStateOf(ExamCategory.UNDEFINED)
        private set

    var selectedSubMode by mutableStateOf(ExamSubMode.ALL_QUESTIONS)
        private set

    var chosenSubject by mutableStateOf("")
        private set

    private val _subjects = mutableStateListOf<ExamSubject>()

    private val _subjectsStats = mutableStateListOf<SubjectWithStatistics>()

    private val _isStarted = MutableStateFlow(false)
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading
        .onStart {
            updateSubjects()
        }
        .stateIn(coroutineScope, SharingStarted.WhileSubscribed(), false)

    fun start() {
        coroutineScope.launch(dispatcher) {
            if (!_isStarted.value) {
                Timber.i("Started by subject overview screen")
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

    private fun updateSubjects() {
        coroutineScope.launch(dispatcher) {
            selectedCategory = appSettings.getSelectedCategory()
            val subjects: List<ExamSubject> = when (selectedCategory) {
                ExamCategory.PNB -> ExamCategorySubjects.PNB.subjects
                ExamCategory.PER -> ExamCategorySubjects.PER.subjects
                ExamCategory.PER_REDUCED -> ExamCategorySubjects.PER_REDUCED.subjects
                ExamCategory.PY -> ExamCategorySubjects.PY.subjects
                ExamCategory.CY -> ExamCategorySubjects.CY.subjects
                else -> emptyList()
            }
            _subjects.clear()
            _subjects.addAll(subjects)
            updateSubjectsStats()
        }
    }

    private fun setSelectedSubject(subject: ExamSubject) {
        chosenSubject = subject.title
    }

    private fun updateSubjectsStats(): List<SubjectWithStatistics> {
        coroutineScope.launch(dispatcher) {
            val userId = appSettings.getCurrentUserId()
            val statistics = if (selectedCategory == ExamCategory.PNB) {
                (examRepository.getQuestionSubjectsWithStatistics(ExamCategory.PNB, userId)
                        + examRepository.getQuestionSubjectsWithStatistics(ExamCategory.PER, userId))
                    .distinct()
                    .filter {
                        ExamCategorySubjects.PNB.subjects
                            .map { it.title }
                            .contains(it.subject.title)
                    }
            } else if (selectedCategory == ExamCategory.PER_REDUCED) {
                examRepository.getQuestionSubjectsWithStatistics(ExamCategory.PER, userId)
                    .toMutableList()
                    .filter {
                        ExamCategorySubjects.PER_REDUCED.subjects
                            .map { it.title }
                            .contains(it.subject.title)
                    }
            } else {
                examRepository.getQuestionSubjectsWithStatistics(selectedCategory, userId)
            }

            _subjectsStats.clear()
            _subjectsStats.addAll(statistics.sortedBy { it.subject.order })
            Timber.i("Fetched actual statistics with size: ${statistics.size}")
            Timber.i("Updated subjects stats flow with stats of size: ${_subjectsStats.size}")
            _isLoading.value = false
        }

        return _subjectsStats
    }

    fun getStatistics(): List<ExamSubjectStatisticsUi> {
        return _subjectsStats.map {
            ExamSubjectStatisticsUi(
                subjectWithStats = it,
                onClick = { setSelectedSubject(it.subject) }
            )
        }
    }

    @RequiresPermission(Manifest.permission.INTERNET)
    fun getBanner(context: Context): AdView {
        return adMobManager.getAdaptiveBanner(context = context)
    }

    fun loadAndShowInterstitialAd(context: Context) {
        coroutineScope.launch(dispatcher) {
            delay(Random.randomDelay())
            adMobManager.showInterstitialAd(context)
        }
    }
}