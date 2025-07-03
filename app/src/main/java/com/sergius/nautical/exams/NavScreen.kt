package com.sergius.nautical.exams

sealed class NavScreen(val route: String) {
    object Intro: NavScreen("intro")
    object Authorize: NavScreen("authorize")
    object Start: NavScreen("start")
    object ExamBySubject: NavScreen("exam_by_subject")
    object ExamBySubjectOverview: NavScreen("exam_by_subject_overview")
    object SimulateExamRoot: NavScreen("simulate_exam_root")
    object SimulateExam: NavScreen("simulate_exam")
    object SimulateExamOverView: NavScreen("simulate_exam_overview")
    object ExamResult: NavScreen("exam_result")
    object SettingsOverview: NavScreen("settings_overview")
    object Settings: NavScreen("settings")
    object Document: NavScreen("document")
    object DocumentScreen: NavScreen("document_screen")
}