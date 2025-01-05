package com.sergius.exam.domain

import com.sergius.core.domain.exam.AnswerOption

data class AnswerResultUi(
    val id: String,
    val questionId: String,
    val questionNumber: Int,
    val question: QuestionUiDto? = null,
    val selectedOption: AnswerOption? = null,
    val correctOption: AnswerOption? = null,
    val isCorrect: Boolean? = null,
    val examResultId: String? = null
)
