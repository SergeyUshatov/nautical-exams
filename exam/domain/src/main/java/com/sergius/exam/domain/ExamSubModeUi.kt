package com.sergius.exam.domain

import com.sergius.core.domain.exam.ExamSubMode

data class ExamSubModeUi(
    val mode: ExamSubMode,
    val selected: Boolean,
    val onClick: () -> Unit = {}
)
