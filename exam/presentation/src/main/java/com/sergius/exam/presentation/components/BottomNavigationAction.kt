package com.sergius.exam.presentation.components

sealed interface BottomNavigationAction {
    data object onExamBySubjectClick: BottomNavigationAction
    data object onSimulateExamClick: BottomNavigationAction
    data object onSettingsClick: BottomNavigationAction
}