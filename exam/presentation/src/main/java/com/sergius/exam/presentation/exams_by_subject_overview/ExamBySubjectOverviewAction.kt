package com.sergius.exam.presentation.exams_by_subject_overview

sealed interface ExamBySubjectOverviewAction {
    data object OnSubjectClick: ExamBySubjectOverviewAction
    data object OnSubModeClick: ExamBySubjectOverviewAction
}