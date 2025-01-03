package com.sergius.exam.presentation.settings

interface SettingOverviewAction {
    data object OnSyncQuestionsClick : SettingOverviewAction
    data object OnGetExamResultClick : SettingOverviewAction
}