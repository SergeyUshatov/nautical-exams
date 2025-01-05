package com.sergius.core.domain.exam

data class Answer(
    val id: String? = null,
    val answeredAt: Long = 0,
    val questionId: String,
    val questionNumber: Int,
    val selectedOption: AnswerOption? = null,
    val correctOption: AnswerOption? = null,
    val examResultId: String? = null
)
