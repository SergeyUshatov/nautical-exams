package com.sergius.exam.presentation.document.di

import com.sergius.exam.presentation.document.DocumentViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val documentModule = module {
    viewModelOf(::DocumentViewModel)
}