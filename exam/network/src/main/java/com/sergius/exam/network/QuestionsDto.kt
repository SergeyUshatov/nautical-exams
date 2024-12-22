package com.sergius.exam.network

import kotlinx.serialization.Serializable

@Serializable
data class QuestionsDto(
    val questions: List<QuestionDto> = emptyList()
)
