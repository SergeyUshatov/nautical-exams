package com.sergius.exam.presentation.exam_result

import com.sergius.admob.data.IAdManager
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.exam.presentation.ExamViewModel
import com.sergius.exam.presentation.mappers.toExamResultUi
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlin.time.Duration.Companion.milliseconds

class ExamResultViewModel(
    examRepository: ExamRepository,
    appSettings: AppSettings,
    adMobManager: IAdManager,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher)
) : ExamViewModel(
    examRepository = examRepository,
    appSettings = appSettings,
    adMobManager = adMobManager,
    dispatcher = dispatcher,
    coroutineScope = coroutineScope
) {
    private val _state = MutableStateFlow(ExamResultState())
    val state = _state
        .onStart {
            val examId = appSettings.getSelectedExamResultId()
            val isPremium = appSettings.isPremiumUser()
            val examResult = examRepository.getExamResult(examId).toExamResultUi()
            _state.update {
                it.copy(
                    examResult = examResult,
                    isPremiumUser = isPremium,
                    isLoading = false
                )
            }
        }
        .stateIn(
            scope = coroutineScope,
            started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(),
            initialValue = ExamResultState(isLoading = true)
        )
}