package com.sergius.exam.domain

import com.sergius.core.domain.exam.AnswerOption
import kotlinx.serialization.Serializable

@Serializable
data class QuestionOptionUiDto(
    val id: String,
    val answerOption: AnswerOption,
    val optionText: String,
    val isCorrect: Boolean,
    var selected: Boolean
)