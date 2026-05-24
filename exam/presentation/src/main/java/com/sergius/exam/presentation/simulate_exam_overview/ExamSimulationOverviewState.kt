package com.sergius.exam.presentation.simulate_exam_overview

import com.sergius.core.domain.exam.ExamCategory
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.domain.ExamHistoryUI

data class ExamSimulationOverviewState(
    val isLoading: Boolean = false,
    val examCategory: ExamCategoryUi = ExamCategoryUi(ExamCategory.UNDEFINED),
    val history: List<ExamHistoryUI> = listOf(),
    val isPremiumUser: Boolean = false
)
