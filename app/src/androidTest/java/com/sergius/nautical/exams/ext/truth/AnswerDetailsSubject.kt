package com.sergius.nautical.exams.ext.truth

import com.google.common.truth.FailureMetadata
import com.google.common.truth.Subject
import com.google.common.truth.Truth
import com.sergius.core.domain.exam.AnswerDetails
import com.sergius.core.domain.exam.AnswerOption
import com.sergius.core.domain.exam.ExamResultId

class AnswerDetailsSubject(
    metadata: FailureMetadata,
    subject: AnswerDetails?
) : Subject(metadata, subject
) {
    private var actual: AnswerDetails? = null

    init {
        this.actual = subject
    }

    fun hasId(expectedId: String): AnswerDetailsSubject {
        id().isEqualTo(expectedId)
        return this
    }

    fun hasQuestionId(expectedQuestionId: String): AnswerDetailsSubject {
        questionId().isEqualTo(expectedQuestionId)
        return this
    }

    fun hasSelectedOption(expectedSelectedOption: AnswerOption): AnswerDetailsSubject {
        selectedOption().isEqualTo(expectedSelectedOption)
        return this
    }

    fun hasCorrectOption(expectedCorrectOption: AnswerOption): AnswerDetailsSubject {
        correctOption().isEqualTo(expectedCorrectOption)
        return this
    }

    fun hasAnsweredAt(expectedAnsweredAt: Long): AnswerDetailsSubject {
        answeredAt().isAtLeast(expectedAnsweredAt)
        return this
    }

    fun hasQuestionNumber(expectedNumber: Int): AnswerDetailsSubject {
        questionNumber().isEqualTo(expectedNumber)
        return this
    }

    fun isCorrect(expectedValue: Boolean): AnswerDetailsSubject {
        isCorrect().isEqualTo(expectedValue)
        return this
    }

    fun hasExamResultId(expectedId: ExamResultId): AnswerDetailsSubject {
        examResultId().isNotEmpty()
        examResultId().isEqualTo(expectedId)
        return this
    }

    private fun id() = check("id").that(actual!!.id)
    private fun answeredAt() = check("answeredAt").that(actual!!.answeredAt)
    private fun questionId() = check("questionId").that(actual!!.questionId)
    private fun questionNumber() = check("questionNumber").that(actual!!.questionNumber)
    private fun selectedOption() = check("selectedOption").that(actual!!.selectedOption)
    private fun correctOption() = check("correctOption").that(actual!!.correctOption)
    private fun isCorrect() = check("isCorrect").that(actual!!.isCorrect)
    private fun examResultId() = check("examResultId").that(actual!!.examResultId)

    companion object {
        fun assertThat(answerDetails: AnswerDetails?): AnswerDetailsSubject =
            Truth.assertAbout(answerDetails()).that(answerDetails)

        private fun answerDetails(): Factory<AnswerDetailsSubject, AnswerDetails> =
            Factory { metadata, subject -> AnswerDetailsSubject(metadata, subject) }
    }
}