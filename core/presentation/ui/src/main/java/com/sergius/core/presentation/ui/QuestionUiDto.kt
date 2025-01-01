package com.sergius.core.presentation.ui

data class QuestionUiDto(
    val id: String = "",
    val questionNumber: Int = 0,
    val subject: String = "",
    val question: String = "",
    val options: List<QuestionOptionUiDto> = emptyList(),
    var answered: Boolean = false,
)
