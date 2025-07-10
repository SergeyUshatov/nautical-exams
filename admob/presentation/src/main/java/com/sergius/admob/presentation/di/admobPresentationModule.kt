package com.sergius.admob.presentation.di

import com.sergius.admob.presentation.BannerViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val admobPresentationModule = module {
    viewModelOf(::BannerViewModel)
}