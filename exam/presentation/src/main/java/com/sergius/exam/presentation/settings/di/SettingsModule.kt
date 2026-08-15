package com.sergius.exam.presentation.settings.di

import com.sergius.core.data.settings.LegalDocumentHandler
import com.sergius.exam.presentation.settings.AndroidLegalDocumentHandler
import com.sergius.exam.presentation.settings.SettingsViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val settingsModule = module {
    viewModelOf(::SettingsViewModel)
    singleOf(::AndroidLegalDocumentHandler).bind<LegalDocumentHandler>()
}