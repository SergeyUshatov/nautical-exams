package com.sergius.nautical_exams

sealed class NavScreen(val route: String) {
    object Start: NavScreen("start")
    object ExamsOverview: NavScreen("exams_overview")
    object ExamBySubject: NavScreen("exam_by_subject")
    object ExamBySubjectOverview: NavScreen("exam_by_subject_overview")
    object SimulateExam: NavScreen("simulate_exam")
    object SimulateExamOverView: NavScreen("simulate_exam_overview")
    object ExamResult: NavScreen("exam_result")
    object SettingsOverview: NavScreen("settings_overview")
    object Settings: NavScreen("settings")
}