package com.sergius.exam.presentation.store.di

import com.sergius.exam.presentation.store.StoreViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val storeModule = module {
    viewModelOf(::StoreViewModel)
}