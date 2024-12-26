package com.sergius.exam.presentation.exams_overview.util

sealed interface BottomNavigationAction {
    data object onHomeClick: BottomNavigationAction
    data object onTestBySubjectClick: BottomNavigationAction
    data object onSimulateTestClick: BottomNavigationAction
    data object onStatisticsClick: BottomNavigationAction
    data object onSettingsClick: BottomNavigationAction

}