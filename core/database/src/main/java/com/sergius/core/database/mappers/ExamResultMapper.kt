package com.sergius.core.database.mappers

import com.sergius.core.database.entities.ExamResultEntity
import com.sergius.core.database.entities.ExamResultWithAnswersEntity
import com.sergius.core.database.entities.QuestionWithOptions
import com.sergius.core.domain.exam.ExamResult
import org.bson.types.ObjectId

fun ExamResult.toExamResultEntity(): ExamResultEntity {
    return ExamResultEntity(
        id = id ?: ObjectId.get().toHexString(),
        userId = userId,
        createdAt = createdAt ?: System.currentTimeMillis(),
        category = category,
        type = type
    )
}

fun ExamResultWithAnswersEntity.toExamResult(questions: List<QuestionWithOptions>): ExamResult {
    return ExamResult(
        id = examResult.id,
        userId = examResult.userId,
        createdAt = examResult.createdAt,
        category = examResult.category,
        type = examResult.type,
        answers = answers.map { it.toAnswerDetails(questions) }.sortedBy { it.questionNumber }
    )
}