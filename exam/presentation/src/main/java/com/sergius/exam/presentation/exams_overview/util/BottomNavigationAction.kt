package com.sergius.exam.presentation.exams_overview.util

sealed interface BottomNavigationAction {
    data object onHomeClick: BottomNavigationAction
    data object onExamBySubjectClick: BottomNavigationAction
    data object onSimulateExamClick: BottomNavigationAction
    data object onSettingsClick: BottomNavigationAction
}