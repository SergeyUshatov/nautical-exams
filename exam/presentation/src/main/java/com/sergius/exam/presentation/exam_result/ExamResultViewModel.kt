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

class ExamResultViewModel(
    private val examRepository: ExamRepository
) : ViewModel() {

    private val _examResult = MutableStateFlow(ExamResultUi())
    val examResult = _examResult.asStateFlow()

    fun updateExamResult(examResultId: ExamResultId) {
        if (!examResult.value.isValid()) {
            viewModelScope.launch {
                val examResult1 = examRepository.getExamResult(examResultId)
                val toExamResultUi = examResult1.toExamResultUi()
                _examResult.value = toExamResultUi
            }
        }
    }
}