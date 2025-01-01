package com.sergius.exam.presentation.mappers

import com.sergius.core.domain.exam.Answer
import com.sergius.core.domain.exam.Question
import com.sergius.core.domain.exam.QuestionOption
import com.sergius.core.presentation.ui.QuestionNumberUiDto
import com.sergius.core.presentation.ui.QuestionOptionUiDto
import com.sergius.core.presentation.ui.QuestionUiDto

fun Question.toQuestionUiDto(): QuestionUiDto {
    return QuestionUiDto(
        id = id!!,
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
        question = question,
        selectedOption = options.find { it.selected }?.answerOption!!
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