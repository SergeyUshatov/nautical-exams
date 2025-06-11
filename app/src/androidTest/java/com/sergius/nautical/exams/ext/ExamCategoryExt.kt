package com.sergius.nautical.exams.ext

import com.sergius.core.domain.exam.ExamCategory

fun ExamCategory.Companion.random(excludingCategories: List<ExamCategory>): ExamCategory {
    return ExamCategory.entries
        .minus(excludingCategories)
        .random()
}