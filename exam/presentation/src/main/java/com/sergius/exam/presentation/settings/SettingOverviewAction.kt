package com.sergius.exam.presentation.settings

interface SettingOverviewAction {
    data object OnSyncQuestionsClick : SettingOverviewAction
    data object OnResetProgress : SettingOverviewAction
    data object OnSignOut : SettingOverviewAction
}