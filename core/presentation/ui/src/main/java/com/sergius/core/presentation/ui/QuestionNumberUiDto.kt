package com.sergius.core.presentation.ui

data class QuestionNumberUiDto(
    var answered: Boolean = false,
    var isCorrect: Boolean = false,
    val questionNumber: Int = 0
)