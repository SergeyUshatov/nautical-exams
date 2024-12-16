package com.sergius.exam.presentation.exams_overview.di

import com.sergius.exam.presentation.exams_overview.ExamsOverviewViewModel
import com.sergius.exam.presentation.exams_overview.TestBySubjectViewModel
import org.koin.androidx.viewmodel.dsl.viewModelOf
import org.koin.dsl.module

val examsOverViewModule = module {
    viewModelOf(::ExamsOverviewViewModel)
    viewModelOf(::TestBySubjectViewModel)
}