package com.sergius.core.domain.exam

import kotlinx.serialization.Serializable

@Serializable
data class QuestionOptionDto(
    val id: String? = null,
    val answerOption: AnswerOptionDto,
    val optionText: String,
    val isCorrect: Boolean
)

fun QuestionOptionDto.toQuestionOption(): QuestionOption {
    return QuestionOption(
        id = id,
        answerOption = AnswerOption.valueOf(answerOption.name),
        optionText = optionText,
        isCorrect = isCorrect
    )
}
