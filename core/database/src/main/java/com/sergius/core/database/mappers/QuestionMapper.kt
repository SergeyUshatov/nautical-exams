package com.sergius.core.database.mappers

import com.sergius.core.database.entities.QuestionEntity
import com.sergius.core.domain.exam.Question
import org.bson.types.ObjectId

fun Question.toQuestionEntity(): QuestionEntity {
    return QuestionEntity(
        id = id ?: ObjectId.get().toString(),
        question = question,
        subject = subject,
        examId = examId,
    )
}

fun QuestionEntity.toQuestion(): Question {
    return Question(
        id = id,
        question = question,
        subject = subject,
        examId = examId
    )
}