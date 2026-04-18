package com.sergius.exam.presentation.settings

interface SettingOverviewAction {
    data object OnSyncQuestionsClick : SettingOverviewAction
    class OnCategorySelected(val value: String) : SettingOverviewAction
    data object OnResetProgress : SettingOverviewAction
    data object OnSignOut : SettingOverviewAction
    data object OnPrivacyPolicyClick : SettingOverviewAction
    data object OnTermsAndConditionsClick : SettingOverviewAction
    data object OnDeleteAccount : SettingOverviewAction
    data object OnSubscribeClick : SettingOverviewAction
}