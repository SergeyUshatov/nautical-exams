package com.sergius.exam.presentation.exam_result

import com.sergius.admob.data.IInterstitialAdManager
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamResultId
import com.sergius.exam.domain.ExamResultUi
import com.sergius.exam.domain.isValid
import com.sergius.exam.presentation.ExamViewModel
import com.sergius.exam.presentation.mappers.toExamResultUi
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

class ExamResultViewModel(
    examRepository: ExamRepository,
    appSettings: AppSettings,
    adMobManager: IInterstitialAdManager,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher)
): ExamViewModel(
    examRepository = examRepository,
    appSettings = appSettings,
    adMobManager = adMobManager,
    dispatcher = dispatcher,
    coroutineScope = coroutineScope
) {
    private val _examResult = MutableStateFlow(ExamResultUi(category = ExamCategory.UNDEFINED))
    val examResult = _examResult.asStateFlow()

    fun updateExamResult(examResultId: ExamResultId) {
        if (examResult.value.isValid()) {
            Timber.i("Exam result already loaded")
        } else {
            coroutineScope.launch(dispatcher) {
                _examResult.value = examRepository.getExamResult(examResultId).toExamResultUi()
            }
        }
    }
}