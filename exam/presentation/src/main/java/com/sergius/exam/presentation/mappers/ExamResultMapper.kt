package com.sergius.exam.presentation.mappers

import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamResult
import com.sergius.core.domain.exam.ExamResultType
import com.sergius.core.domain.exam.ExamStatus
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
        category = category ?: ExamCategory.UNDEFINED,
        type = type ?: ExamResultType.BySubject,
    )
}

fun ExamResult.toExamResultUi(): ExamResultUi {
    val correctAnswers = answers.count { it.selectedOption == it.correctOption }
    val incorrectAnswers = answers.count { it.selectedOption != it.correctOption }
    return ExamResultUi(
        id = id,
        createdAt = createdAt.toString(),
        userId = userId,
        category = category,
        type = type,
        correctAnswers = correctAnswers,
        incorrectAnswers = incorrectAnswers,
        totalQuestions = answers.size,
        status = if (correctAnswers == answers.size) {
            ExamStatus.Passed
        } else {
            ExamStatus.Failed
        },
        answers = answers.map { it.toAnswerResultUi() }
    )
}