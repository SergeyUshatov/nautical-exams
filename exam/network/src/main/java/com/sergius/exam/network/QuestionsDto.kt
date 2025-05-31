package com.sergius.exam.network

import com.sergius.core.domain.exam.QuestionDto
import kotlinx.serialization.Serializable

@Serializable
data class QuestionsDto(
    val questions: List<QuestionDto> = emptyList()
)
