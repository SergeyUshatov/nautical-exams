package com.sergius.core.presentation.ui

data class QuestionUiDto(
    val questionNumber: Int = 0,
    val question: String = "",
    val options: List<QuestionOptionUiDto> = emptyList(),
    var answered: Boolean = false,
)
