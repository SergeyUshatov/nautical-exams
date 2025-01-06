package com.sergius.core.database.mappers

import com.sergius.core.database.views.ExamResultHistoryView
import com.sergius.core.domain.exam.ExamHistory

fun ExamResultHistoryView.toExamHistory(): ExamHistory {
    return ExamHistory(
        id = resultId,
        date = date,
        category = category,
        totalQuestions = totalQuestions,
        correctAnswers = correctAnswers
    )
}