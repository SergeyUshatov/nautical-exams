package com.sergius.exam.domain

import com.sergius.core.domain.exam.ExamSubject
import kotlinx.serialization.Serializable

@Serializable
data class QuestionUiDto(
    val id: String,
    val userId: String? = null,
    val questionNumber: Int = 0,
    val subject: ExamSubject? = null,
    val question: String? = null,
    val options: List<QuestionOptionUiDto> = emptyList(),
    var answered: Boolean = false,
)
