package com.sergius.exam.presentation.mappers

import com.sergius.core.domain.exam.AnswerDetails
import com.sergius.exam.domain.AnswerResultUi

fun AnswerDetails.toAnswerResultUi(): AnswerResultUi {
    return AnswerResultUi(
        id = id ?: "",
        questionId = questionId,
        questionNumber = questionNumber,
        question = question?.toQuestionUiDto(),
        selectedOption = selectedOption,
        correctOption = correctOption,
        isCorrect = isCorrect,
        examResultId = examResultId
    )
}