package com.sergius.exam.presentation.exam_result.di

import com.sergius.exam.presentation.exam_result.ExamResultViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val examResultModule = module {
    viewModelOf(::ExamResultViewModel)
}