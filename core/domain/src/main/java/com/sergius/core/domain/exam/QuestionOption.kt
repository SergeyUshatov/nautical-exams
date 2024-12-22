package com.sergius.core.domain.exam

data class QuestionOption(
    val id: String? = null,
    val answerOption: AnswerOption,
    val optionText: String,
    val isCorrect: Boolean
)
