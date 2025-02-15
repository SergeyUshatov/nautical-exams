package com.sergius.exam.presentation.settings

interface SettingOverviewAction {
    data object OnSyncQuestionsClick : SettingOverviewAction
    class OnCategorySelected(val value: String) : SettingOverviewAction
    data object OnResetProgress : SettingOverviewAction
    data object OnSignOut : SettingOverviewAction
}