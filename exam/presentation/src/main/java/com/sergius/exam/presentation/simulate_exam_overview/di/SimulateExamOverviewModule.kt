package com.sergius.exam.presentation.simulate_exam_overview.di

import com.sergius.exam.presentation.simulate_exam_overview.SimulateExamOverviewViewModel
import org.koin.androidx.viewmodel.dsl.viewModelOf
import org.koin.dsl.module

val simulateExamOverviewModule = module {
    viewModelOf(::SimulateExamOverviewViewModel)
}