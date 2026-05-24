package com.sergius.exam.presentation.components

sealed interface NavigationAction {
    data object onExamBySubjectClick: NavigationAction
    data object onSimulateExamClick: NavigationAction
    data object onSettingsClick: NavigationAction
}