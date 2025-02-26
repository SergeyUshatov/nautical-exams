package com.sergius.exam.presentation.mappers

import com.sergius.core.domain.exam.Answer
import com.sergius.core.domain.exam.Question
import com.sergius.core.domain.exam.QuestionOption
import com.sergius.exam.domain.QuestionNumberUiDto
import com.sergius.exam.domain.QuestionOptionUiDto
import com.sergius.exam.domain.QuestionUiDto

fun Question.toQuestionUiDto(): QuestionUiDto {
    return QuestionUiDto(
        id = id!!,
        userId = "",
        subject = subject,
        question = question,
        options = options.map { it.toQuestionOptionUiDto() }
    )
}

fun QuestionUiDto.toQuestionNumberUiDto(): QuestionNumberUiDto {
    return QuestionNumberUiDto(
        answered = answered,
        isCorrect = false,
        questionNumber = questionNumber
    )
}

fun QuestionUiDto.toAnswer(): Answer {
    return Answer(
        questionId = id,
        userId = if (userId == null || userId!!.isBlank()) "unknown" else userId!!,
        questionNumber = questionNumber,
        selectedOption = options.find { it.selected }?.answerOption,
        correctOption = options.find { it.isCorrect }?.answerOption,
    )
}

fun QuestionOption.toQuestionOptionUiDto(): QuestionOptionUiDto {
    return QuestionOptionUiDto(
        id = id!!,
        answerOption = answerOption,
        optionText = optionText,
        isCorrect = isCorrect,
        selected = false
    )
}