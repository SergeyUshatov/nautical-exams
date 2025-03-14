package com.sergius.exam.truth.extension

import com.google.common.truth.FailureMetadata
import com.google.common.truth.Subject
import com.google.common.truth.Truth
import com.sergius.core.domain.exam.Answer
import com.sergius.core.domain.exam.AnswerOption

class AnswerSubject(
    metadata: FailureMetadata,
    subject: Answer?
): Subject(metadata, subject) {
    private var actual: Answer? = null

    init {
        this.actual = subject
    }

    fun hasNoExamId(): AnswerSubject {
        examResultId().isNull()
        return this
    }

    fun hasNoId(): AnswerSubject {
        id().isNull()
        return this
    }

    fun userIdIsNotEmpty(): AnswerSubject {
        userId().isNotEmpty()
        return this
    }

    fun hasUserId(expectedUserId: String): AnswerSubject {
        userIdIsNotEmpty()
        userId().isEqualTo(expectedUserId)
        return this
    }

    fun hasQuestionId(expectedId: String): AnswerSubject {
        questionId().isNotNull()
        questionId().isEqualTo(expectedId)
        return this
    }

    fun hasQuestionNumber(expectedNumber: Int): AnswerSubject {
        questionNumber().isNotNull()
        questionNumber().isEqualTo(expectedNumber)
        return this
    }

    fun hasSelectedOption(expectedOption: AnswerOption): AnswerSubject {
        selectedOption().isNotNull()
        selectedOption().isEqualTo(expectedOption)
        return this
    }

    fun hasCorrectOption(expectedOption: AnswerOption): AnswerSubject {
        correctOption().isNotNull()
        correctOption().isEqualTo(expectedOption)
        return this
    }

    fun hasNoCorrectOption(): AnswerSubject {
        correctOption().isNull()
        return this
    }

    private fun id() = check("id").that(actual!!.id)
    private fun userId() = check("userId").that(actual!!.userId)
    private fun examResultId() = check("examResultId").that(actual!!.examResultId)
    private fun questionId() = check("questionId").that(actual!!.questionId)
    private fun questionNumber() = check("questionNumber").that(actual!!.questionNumber)
    private fun selectedOption() = check("selectedOption").that(actual!!.selectedOption)
    private fun correctOption() = check("correctOption").that(actual!!.correctOption)

    companion object {
        fun assertThat(answer: Answer?): AnswerSubject {
            return Truth.assertAbout(answer()).that(answer)
        }

        fun answer(): Factory<AnswerSubject, Answer> {
            return Factory { metadata: FailureMetadata, subject: Answer? ->
                AnswerSubject(metadata, subject)
            }
        }
    }
}