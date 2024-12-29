package com.sergius.exam.presentation.simulate_exam.di

import com.sergius.exam.presentation.simulate_exam.SimulateExamViewModel
import org.koin.androidx.viewmodel.dsl.viewModelOf
import org.koin.dsl.module

val simulateExamModule = module {
    viewModelOf(::SimulateExamViewModel)
}