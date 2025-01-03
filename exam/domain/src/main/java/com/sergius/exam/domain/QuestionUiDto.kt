package com.sergius.exam.domain

import kotlinx.serialization.Serializable

@Serializable
data class QuestionUiDto(
    val id: String,
    val questionNumber: Int = 0,
    val subject: String = "",
    val question: String? = null,
    val options: List<QuestionOptionUiDto> = emptyList(),
    var answered: Boolean = false,
)
