package com.sergius.exam.domain

import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamStatus

data class ExamResultUi(
    val id: String? = null,
    val createdAt: String? = null,
    val category: ExamCategory? = null,
    val correctAnswers: Int = 0,
    val incorrectAnswers: Int = 0,
    val totalQuestions: Int = 0,
    val status: ExamStatus = ExamStatus.NotStarted,
    val answers: List<AnswerResultUi> = emptyList(),
)

fun ExamResultUi.isValid(): Boolean {
    return id != null &&
            createdAt != null &&
            category != null
//            correctAnswers >= 0 &&
//            incorrectAnswers >= 0 &&
//            totalQuestions > 0 &&
//            answers.isNotEmpty()
}