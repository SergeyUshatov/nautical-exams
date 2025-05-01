package com.sergius.exam.presentation.exam_result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamResultId
import com.sergius.exam.domain.ExamResultUi
import com.sergius.exam.domain.isValid
import com.sergius.exam.presentation.mappers.toExamResultUi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

class ExamResultViewModel(
    private val examRepository: ExamRepository
) : ViewModel() {

    private val _examResult = MutableStateFlow(ExamResultUi())
    val examResult = _examResult.asStateFlow()

    fun updateExamResult(examResultId: ExamResultId) {
        if (examResult.value.isValid()) {
            Timber.i("Exam result already loaded")
        } else {
            viewModelScope.launch {
                _examResult.value = examRepository.getExamResult(examResultId).toExamResultUi()
            }
        }
    }
}