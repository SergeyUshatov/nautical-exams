package com.sergius.exam.presentation.exams_by_subject_overview.di

import com.sergius.exam.presentation.exams_by_subject_overview.ExamsBySubjectOverviewViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val examsBySubjectOverviewModule = module {
    viewModelOf(::ExamsBySubjectOverviewViewModel)
}