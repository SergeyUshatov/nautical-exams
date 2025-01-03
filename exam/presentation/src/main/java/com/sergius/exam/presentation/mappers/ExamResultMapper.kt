package com.sergius.exam.presentation.mappers

import com.sergius.core.domain.exam.Answer
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamResult
import com.sergius.exam.domain.ExamResultUi
import com.sergius.exam.domain.ExamStatus
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

fun ExamResultUi.toExamResult(): ExamResult {
    return ExamResult(
        id = id,
        createdAt = if (createdAt == null) {
            System.currentTimeMillis()
        } else {
            val dateFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")
            val parsed = ZonedDateTime.parse(createdAt, dateFormat)
            parsed.toInstant().toEpochMilli()
        },
        category = category ?: ExamCategory.PER
    )
}

fun ExamResult.toExamResultUi(): ExamResultUi {
    val correctAnswers = answers.count { it.selectedOption == it.correctOption }
    val incorrectAnswers = answers.count { it.selectedOption != it.correctOption }
    return ExamResultUi(
        id = id,
        createdAt = createdAt.toString(),
        category = category,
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