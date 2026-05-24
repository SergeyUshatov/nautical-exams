package com.sergius.exam.presentation.exams_by_subject_overview

import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.domain.ExamSubModeUi
import com.sergius.exam.domain.ExamSubjectStatisticsUi

data class ExamBySubjectOverviewState(
    val isLoading: Boolean = false,
    val categoryUi: ExamCategoryUi = ExamCategoryUi(category = ExamCategory.UNDEFINED),
    val subModes: List<ExamSubModeUi> = ExamSubMode.entries
        .map {
            ExamSubModeUi(
                mode = it,
                selected = false
            )
        },
    val subjectsStats: List<ExamSubjectStatisticsUi> = listOf(),
    val isPremiumUser: Boolean = false
)
