package com.sergius.exam.domain

data class QuestionNumberUiDto(
    var answered: Boolean = false,
    var isCorrect: Boolean = false,
    val questionNumber: Int = 0
)