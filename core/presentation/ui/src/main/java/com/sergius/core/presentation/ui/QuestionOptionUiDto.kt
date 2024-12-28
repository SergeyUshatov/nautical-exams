package com.sergius.core.presentation.ui

import com.sergius.core.domain.exam.AnswerOption

data class QuestionOptionUiDto(
    val id: String,
    val answerOption: AnswerOption,
    val optionText: String,
    val isCorrect: Boolean,
    var selected: Boolean
)