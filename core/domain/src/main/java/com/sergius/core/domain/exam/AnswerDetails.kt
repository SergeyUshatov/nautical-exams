package com.sergius.core.domain.exam

data class AnswerDetails(
    val id: String? = null,
    val answeredAt: Long = 0,
    val questionId: String,
    val questionNumber: Int,
    val question: Question? = null,
    val selectedOption: AnswerOption? = null,
    val correctOption: AnswerOption? = null,
    val isCorrect: Boolean? = null,
    val examResultId: String? = null
)
