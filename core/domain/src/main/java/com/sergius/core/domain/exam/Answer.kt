package com.sergius.core.domain.exam

data class Answer(
    val id: String? = null,
    val questionId: String,
    val question: String,
    val selectedOption: AnswerOption
)
