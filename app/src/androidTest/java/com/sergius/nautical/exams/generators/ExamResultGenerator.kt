package com.sergius.nautical.exams.generators

import com.sergius.core.domain.exam.AnswerDetails
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamResult
import com.sergius.core.domain.exam.ExamResultType
import java.util.UUID

fun generateExamResult(
    userId: String,
    category: ExamCategory,
    type: ExamResultType,
    answers: List<AnswerDetails> = emptyList()
): ExamResult {
    return ExamResult(
        id = UUID.randomUUID().toString(),
        createdAt = System.currentTimeMillis(),
        category = category,
        type = type,
        userId = userId,
        answers = answers
    )
}