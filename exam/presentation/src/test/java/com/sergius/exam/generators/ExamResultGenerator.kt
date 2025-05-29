package com.sergius.exam.generators

import com.sergius.core.domain.exam.AnswerDetails
import com.sergius.core.domain.exam.AnswerOption
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamCategorySubjects
import com.sergius.core.domain.exam.ExamResult
import com.sergius.core.domain.exam.ExamResultType
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.Question
import com.sergius.core.domain.exam.QuestionOption
import java.util.UUID

fun generateExamResult(
    id: String = UUID.randomUUID().toString(),
    userId: String,
    category: ExamCategory,
    type: ExamResultType,
    answers: List<AnswerDetails> = emptyList()
): ExamResult {
    return ExamResult(
        id = id,
        createdAt = System.currentTimeMillis(),
        category = category,
        type = type,
        userId = userId,
        answers = answers
    )
}

fun generateOptions(): List<QuestionOption> {
    val correctAnswerOption = AnswerOption.entries.random()
    val correctOption = listOf(
        QuestionOption(
            id = UUID.randomUUID().toString(),
            answerOption = correctAnswerOption,
            optionText = "Correct Option $correctAnswerOption",
            isCorrect = true
        )
    )

    val incorrectOptions = AnswerOption.entries.minus(correctAnswerOption)
        .map {
            QuestionOption(
                id = UUID.randomUUID().toString(),
                answerOption = it,
                optionText = "Incorrect Option $correctAnswerOption",
                isCorrect = false
            )
        }

    return (correctOption + incorrectOptions).sortedBy { it.answerOption }
}

fun generateQuestion(subject: ExamSubject) = Question(
    id = UUID.randomUUID().toString(),
    question = "Sample question?",
    subject = subject,
    options = generateOptions()
)

fun generateQuestions() = ExamCategorySubjects.entries
    .map {
        it.subjects
            .map { subject ->
                (1..subject.questionsAmount).map {
                    generateQuestion(subject = subject)
                }
            }
            .flatten()
    }
    .flatten()

fun generateCorrectAnswers(questions: List<Question>, examResultId: String) = questions
    .map {
        val selectedOption = it.options
            .firstOrNull { option -> option.isCorrect }
            ?.answerOption ?: AnswerOption.A
        AnswerDetails(
            id = UUID.randomUUID().toString(),
            answeredAt = System.currentTimeMillis(),
            questionId = it.id!!,
            questionNumber = questions.indexOf(it) + 1,
            question = it,
            selectedOption = selectedOption,
            correctOption = selectedOption,
            isCorrect = true,
            examResultId = examResultId
        )
    }

fun generateIncorrectAnswers(questions: List<Question>, examResultId: String) = questions
    .map {
        val correctOption = it.options
            .first { option -> option.isCorrect }

        val selectedOption = it.options.minus(correctOption).random()

        AnswerDetails(
            id = UUID.randomUUID().toString(),
            answeredAt = System.currentTimeMillis(),
            questionId = it.id!!,
            questionNumber = questions.indexOf(it) + 1,
            question = it,
            selectedOption = selectedOption.answerOption,
            correctOption = correctOption.answerOption,
            isCorrect = selectedOption.answerOption == correctOption.answerOption,
            examResultId = examResultId
        )
    }

