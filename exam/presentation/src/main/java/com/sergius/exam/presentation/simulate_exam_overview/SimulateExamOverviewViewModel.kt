package com.sergius.exam.presentation.simulate_exam_overview

import com.sergius.admob.data.IAdManager
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.presentation.ExamViewModel
import com.sergius.exam.presentation.mappers.toExamHistoryUI
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SimulateExamOverviewViewModel(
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
    private val _state = MutableStateFlow(ExamSimulationOverviewState())
    val state = _state
        .onStart {
            val selectedCategory = appSettings.getSelectedCategory()
            val isPremiumUser = appSettings.isPremiumUser()
            val history = examRepository.getExamsHistory(selectedCategory)
                .map {
                    it.toExamHistoryUI().copy(
                        onClick = {
                            coroutineScope.launch {
                                appSettings.setSelectedExamResultId(it.id)
                            }
                        }
                    )
                }

            _state.update {
                it.copy(
                    examCategory = ExamCategoryUi(selectedCategory),
                    history = history,
                    isPremiumUser = isPremiumUser,
                    isLoading = false
                )
            }
        }
        .stateIn(
            scope = coroutineScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ExamSimulationOverviewState(isLoading = true)
        )
}