package com.sergius.nautical_exams.generators

import com.sergius.core.domain.exam.Answer
import com.sergius.core.domain.exam.AnswerOption
import com.sergius.core.domain.exam.Question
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

fun generateAnswer(
    userId: String,
    questionId: String,
    examResultId: String,
    selectedOption: AnswerOption,
    correctOption: AnswerOption
): Answer {
    return Answer(
        id = UUID.randomUUID().toString(),
        userId = userId,
        answeredAt = System.currentTimeMillis(),
        questionId = questionId,
        questionNumber = Random(100).nextInt(),
        selectedOption = selectedOption,
        correctOption = correctOption,
        examResultId = examResultId
    )
}

fun generateAnswers(userId: String, questionIds: List<String>, examResultId: String): List<Answer> {
    return questionIds.map {
        generateAnswer(userId = userId, questionId = it, examResultId = examResultId)
    }
}

fun generateAnswers(userId: String, questions: List<Question>, examResultId: String, amountOfCorrectAnswers: Int): List<Answer> {
    val correctAnswers = if (amountOfCorrectAnswers > 0) {
        questions.take(amountOfCorrectAnswers).map {
            val correctOption = it.options.first { option -> option.isCorrect }.answerOption
            generateAnswer(
                userId = userId,
                questionId = it.id!!,
                examResultId = examResultId,
                selectedOption = correctOption,
                correctOption = correctOption
            )
        }
    } else emptyList()

    val incorrectAnswers = questions.drop(amountOfCorrectAnswers).map {
        val selectedOption = it.options.filter { option -> !option.isCorrect }.random().answerOption
        val correctOption = it.options.first { option -> option.isCorrect }.answerOption
        generateAnswer(
            userId = userId,
            questionId = it.id!!,
            examResultId = examResultId,
            selectedOption = selectedOption,
            correctOption = correctOption
        )
    }

    return correctAnswers + incorrectAnswers
}