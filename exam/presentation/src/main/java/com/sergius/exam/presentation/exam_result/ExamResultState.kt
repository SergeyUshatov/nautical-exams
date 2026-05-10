package com.sergius.exam.presentation.exam_result

import com.sergius.core.domain.exam.ExamCategory
import com.sergius.exam.domain.ExamResultUi

data class ExamResultState(
    val isLoading: Boolean = false,
    val isPremiumUser: Boolean = false,
    val examResult: ExamResultUi = ExamResultUi(category = ExamCategory.UNDEFINED)
)
