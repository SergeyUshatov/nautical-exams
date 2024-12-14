package com.sergius.exam.domain

import com.sergius.core.domain.ExamCategory

data class ExamCategoryUi(
    val category: ExamCategory,
    val selected: Boolean,
    val onClick: () -> Unit = {}
)
