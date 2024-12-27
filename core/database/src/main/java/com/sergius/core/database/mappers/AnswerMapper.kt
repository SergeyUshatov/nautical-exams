package com.sergius.core.database.mappers

import com.sergius.core.database.entities.AnswerEntity
import com.sergius.core.domain.exam.Answer
import org.bson.types.ObjectId

fun Answer.toAnswerEntity(): AnswerEntity {
    return AnswerEntity(
        id = id ?: ObjectId.get().toHexString(),
        questionId = questionId,
        question = question,
        selectedOption = selectedOption
    )
}

fun AnswerEntity.toAnswer(): Answer {
    return Answer(
        id = id,
        questionId = questionId,
        question = question,
        selectedOption = selectedOption
    )
}