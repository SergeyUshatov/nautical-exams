package com.sergius.exam.presentation.exams_overview.util

sealed interface ExamOverviewAction {
    data object onSyncQuestionsClick: ExamOverviewAction
    data object onCategoryClick: ExamOverviewAction
}