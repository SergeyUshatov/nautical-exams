package com.sergius.exam.presentation.exams_by_subject_overview

import com.sergius.admob.data.IAdManager
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamCategorySubjects
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.domain.ExamSubModeUi
import com.sergius.exam.domain.ExamSubjectStatisticsUi
import com.sergius.exam.presentation.ExamViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
class ExamsBySubjectOverviewViewModel(
    examRepository: ExamRepository,
    appSettings: AppSettings,
    adMobManager: IAdManager,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher),
) : ExamViewModel(
    examRepository = examRepository,
    appSettings = appSettings,
    adMobManager = adMobManager,
    dispatcher = dispatcher,
    coroutineScope = coroutineScope
) {
    private val _syncedQuestionsState = examRepository.questionsAmountAsFlow()
        .distinctUntilChanged()
        .sample(1_000.milliseconds)
        .stateIn(
            coroutineScope,
            SharingStarted.WhileSubscribed(5_000.milliseconds),
            0
        )

    private val userIdFlow = appSettings.getCurrentUserIdAsFlow()
    private val selectedCategoryFlow = appSettings.getSelectedCategoryAsFlow()
    private val isPremiumFlow = appSettings.isPremiumUserAsFlow()

    private val _state = MutableStateFlow(ExamBySubjectOverviewState())
    val state = combine(
        _state,
        _syncedQuestionsState,
        userIdFlow,
        isPremiumFlow,
        selectedCategoryFlow
    ) { uiState, questionsAmountLocal, userId, isPremium, selectedCategory ->
        val statistics = when (selectedCategory) {
            ExamCategory.PNB -> {
                (examRepository.getQuestionSubjectsWithStatistics(ExamCategory.PNB, userId)
                        + examRepository.getQuestionSubjectsWithStatistics(ExamCategory.PER, userId))
                    .distinct()
                    .filter {
                        ExamCategorySubjects.PNB.subjects
                            .map { it.name }
                            .contains(it.subject.name)
                    }
            }

            ExamCategory.PER_REDUCED -> {
                examRepository.getQuestionSubjectsWithStatistics(ExamCategory.PER, userId)
                    .toMutableList()
                    .filter {
                        ExamCategorySubjects.PER_REDUCED.subjects
                            .map { it.name }
                            .contains(it.subject.name)
                    }
            }

            else -> {
                examRepository.getQuestionSubjectsWithStatistics(selectedCategory, userId)
            }
        }

        val subMode = appSettings.getSelectedSubMode()
        val subModes = ExamSubMode.entries.map {
            ExamSubModeUi(
                mode = it,
                selected = it == subMode,
                onClick = {
                    setCurrentSubMode(it)
                }
            )
        }

        uiState.copy(
            categoryUi = ExamCategoryUi(category = selectedCategory),
            subModes = subModes,
            subjectsStats = statistics
                .map {
                    ExamSubjectStatisticsUi(
                        subjectWithStats = it,
                        onClick = {
                            coroutineScope.launch {
                                appSettings.setSelectedSubject(it.subject)
                            }
                        }
                    )
                }
                .sortedBy { it.subjectWithStats.subject.order },
            isLoading = questionsAmountLocal == 0,
            isPremiumUser = isPremium
        )
    }
        .stateIn(
            coroutineScope,
            SharingStarted.WhileSubscribed(2_000),
            ExamBySubjectOverviewState(isLoading = true)
        )

    private fun setCurrentSubMode(mode: ExamSubMode) {
        coroutineScope.launch(dispatcher) {
            val subModes = _state.value.subModes.map {
                if (it.mode == mode) {
                    it.copy(selected = true)
                } else {
                    it.copy(selected = false)
                }
            }
            appSettings.setSelectedSubMode(mode)
            _state.update {
                it.copy(subModes = subModes)
            }
        }
    }
}