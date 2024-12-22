package com.sergius.exam.presentation.exams_overview.util

sealed interface ExamsOverviewAction {
    data object onHomeClick: ExamsOverviewAction
    data object onTestBySubjectClick: ExamsOverviewAction
    data object onSimulateTestClick: ExamsOverviewAction
    data object onStatisticsClick: ExamsOverviewAction
    data object onSettingsClick: ExamsOverviewAction
    data object onFetchExamsClick: ExamsOverviewAction
}