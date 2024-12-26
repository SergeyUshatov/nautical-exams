package com.sergius.exam.presentation.exams_by_subject_overview

sealed interface ExamBySubjectOverviewAction {
    data object onSubjectClick: ExamBySubjectOverviewAction
    data object onCategoryClick: ExamBySubjectOverviewAction
}