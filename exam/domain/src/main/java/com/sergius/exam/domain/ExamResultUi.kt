package com.sergius.exam.domain

import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamResultType
import com.sergius.core.domain.exam.ExamStatus
import com.sergius.core.domain.exam.ExamSubject

data class ExamResultUi(
    val id: String? = null,
    val createdAt: String? = null,
    val category: ExamCategory,
    val type: ExamResultType? = null,
    val userId: String? = null,
    val correctAnswers: Int = 0,
    val incorrectAnswers: Int = 0,
    val totalQuestions: Int = 0,
    val correctBySubject: Map<ExamSubject, Int> = emptyMap(),
    val status: ExamStatus = ExamStatus.NotStarted,
    val answers: List<AnswerResultUi> = emptyList(),
)

fun ExamResultUi.isValid(): Boolean {
    return id != null &&
            createdAt != null &&
            category in (ExamCategory.entries.minus(ExamCategory.UNDEFINED))
}

fun ExamResultUi.answeredQuestions() = answers.filter { it.selectedOption != null }