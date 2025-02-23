package com.sergius.core.database.mappers

import com.sergius.core.database.entities.AnswerEntity
import com.sergius.core.database.entities.QuestionWithOptions
import com.sergius.core.domain.exam.Answer
import com.sergius.core.domain.exam.AnswerDetails
import org.bson.types.ObjectId

fun Answer.toAnswerEntity(): AnswerEntity {
    return AnswerEntity(
        id = id ?: ObjectId.get().toHexString(),
        userId = userId,
        answeredAt = System.currentTimeMillis(),
        questionId = questionId,
        questionNumber = questionNumber,
        selectedOption = selectedOption,
        correctOption = correctOption,
        examResultId = examResultId!!,
    )
}

fun AnswerEntity.toAnswer(): Answer {
    return Answer(
        id = id,
        userId = userId,
        answeredAt = answeredAt,
        questionId = questionId,
        questionNumber = questionNumber,
        selectedOption = selectedOption,
        correctOption = correctOption,
        examResultId = examResultId
    )
}

fun AnswerEntity.toAnswerDetails(): AnswerDetails {
    return AnswerDetails(
        id = id,
        answeredAt = answeredAt,
        questionId = questionId,
        questionNumber = questionNumber,
        selectedOption = selectedOption,
        correctOption = correctOption,
        examResultId = examResultId,
    )
}

fun AnswerEntity.toAnswerDetails(questions: List<QuestionWithOptions>): AnswerDetails {
    return AnswerDetails(
        id = id,
        answeredAt = answeredAt,
        questionId = questionId,
        questionNumber = questionNumber,
        selectedOption = selectedOption,
        correctOption = correctOption,
        examResultId = examResultId,
        question = questions.find { it.question.id == questionId }?.toQuestion(),
        isCorrect = selectedOption == correctOption
    )
}