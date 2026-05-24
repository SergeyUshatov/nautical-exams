package com.sergius.exam.presentation.settings

import com.sergius.core.domain.exam.ExamCategory

data class SettingsState(
    val isLoading: Boolean = false,
    val selectedCategory: ExamCategory = ExamCategory.UNDEFINED,
    val isPremiumUser: Boolean = false
)
