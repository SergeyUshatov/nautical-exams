package com.sergius.exam.presentation.exam_by_subject.di

import com.sergius.exam.presentation.exam_by_subject.ExamBySubjectViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val examBySubjectModule = module {
    viewModelOf(::ExamBySubjectViewModel)
}