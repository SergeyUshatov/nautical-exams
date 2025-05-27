package com.sergius.exam.presentation.mappers

import com.sergius.core.domain.exam.ExamResult
import com.sergius.core.domain.exam.ExamResultType
import com.sergius.core.domain.exam.correctAnswers
import com.sergius.core.domain.exam.correctBySubject
import com.sergius.core.domain.exam.incorrectAnswers
import com.sergius.core.domain.exam.verify
import com.sergius.core.domain.ext.toCreatedAt
import com.sergius.exam.domain.ExamResultUi

fun ExamResultUi.toExamResult(): ExamResult {
    return ExamResult(
        id = id,
        userId = userId ?: "guest",
        createdAt = if (createdAt == null) {
            System.currentTimeMillis()
        } else {
            createdAt?.toCreatedAt()
        },
        category = category,
        type = type ?: ExamResultType.BySubject,
    )
}

fun ExamResult.toExamResultUi(): ExamResultUi {
    return ExamResultUi(
        id = id,
        createdAt = createdAt.toString(),
        userId = userId,
        category = category,
        type = type,
        correctAnswers = correctAnswers(),
        incorrectAnswers = incorrectAnswers(),
        correctBySubject = correctBySubject(),
        totalQuestions = answers.size,
        status = verify(),
        answers = answers.map { it.toAnswerResultUi() }
    )
}