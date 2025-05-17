package com.sergius.nautical_exams.generators

import com.sergius.core.domain.exam.Answer
import com.sergius.core.domain.exam.AnswerOption
import java.util.UUID
import kotlin.random.Random

fun generateAnswer(userId: String, questionId: String, examResultId: String): Answer {
    return Answer(
        id = UUID.randomUUID().toString(),
        userId = userId,
        answeredAt = System.currentTimeMillis(),
        questionId = questionId,
        questionNumber = Random(100).nextInt(),
        selectedOption = AnswerOption.entries.random(),
        correctOption = AnswerOption.entries.random(),
        examResultId = examResultId
    )
}

fun generateAnswers(userId: String, questionIds: List<String>, examResultId: String): List<Answer> {
    return questionIds.map {
        generateAnswer(userId = userId, questionId = it, examResultId = examResultId)
    }
}