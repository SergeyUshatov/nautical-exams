package com.sergius.nautical_exams

sealed class NavScreen(val route: String) {
//    object MainOverview: NavScreen("main_overview")
    object Start: NavScreen("start")
    object ExamsOverview: NavScreen("exams_overview")
    object TestBySubject: NavScreen("test_by_subject")
    object TestBySubjectOverview: NavScreen("test_by_subject_overview")
    object ExamBySubject: NavScreen("exam_by_subject")
    object ExamBySubjectOverview: NavScreen("exam_by_subject_overview")
    object SimulateTest: NavScreen("simulate_test")
    object StatisticsOverview: NavScreen("statistics_overview")
}