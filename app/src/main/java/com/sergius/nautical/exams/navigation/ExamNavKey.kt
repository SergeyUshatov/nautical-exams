package com.sergius.nautical.exams.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object AuthorizeNavKey : NavKey

@Serializable
data object ExamBySubjectOverviewNavKey: NavKey

@Serializable
data object ExamBySubjectNavKey : NavKey

@Serializable
data object SimulateExamOverviewNavKey: NavKey

@Serializable
data object SimulateExamNavKey: NavKey

@Serializable
data object ExamResultNavKey: NavKey

@Serializable
data object SettingsOverviewNavKey: NavKey

@Serializable
data object SubscribeNavKey: NavKey {
}

@Serializable
data class DocumentScreenNavKey(val documentType: String): NavKey