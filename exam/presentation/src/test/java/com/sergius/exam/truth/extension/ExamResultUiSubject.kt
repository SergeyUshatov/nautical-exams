package com.sergius.exam.truth.extension

import com.google.common.truth.FailureMetadata
import com.google.common.truth.Subject
import com.google.common.truth.Truth
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamResultType
import com.sergius.core.domain.exam.ExamStatus
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.exam.domain.AnswerResultUi
import com.sergius.exam.domain.ExamResultUi
import com.sergius.exam.domain.isValid
import kotlin.math.abs

class ExamResultUiSubject(
    metadata: FailureMetadata,
    subject: ExamResultUi?
) : Subject(
    metadata, subject
) {
    private var actual: ExamResultUi? = null

    init {
        this.actual = subject
    }

    fun hasId(expectedId: String): ExamResultUiSubject {
        id().isNotNull()
        id().isEqualTo(expectedId)
        return this
    }

    fun hasCategory(expectedCategory: ExamCategory): ExamResultUiSubject {
        category().isEqualTo(expectedCategory)
        return this
    }

    fun hasType(expectedType: ExamResultType): ExamResultUiSubject {
        type().isEqualTo(expectedType)
        return this
    }

    fun hasUserId(expectedUserId: String): ExamResultUiSubject {
        userId().isEqualTo(expectedUserId)
        return this
    }

    fun hasCreatedAt(expectedCreatedAtStr: String, tolerance: Long = 1000L): ExamResultUiSubject {
        val actualCreatedAt = actual?.createdAt?.toLong() ?: 0L
        val expectedCreatedAt = expectedCreatedAtStr.toLong()
        val actualDifference = abs(actualCreatedAt - expectedCreatedAt)
        check("createdAt difference").that(actualDifference).isAtMost(tolerance)
        return this
    }

    fun hasCorrectAnswers(expectedCorrectAnswers: Int): ExamResultUiSubject {
        correctAnswers().isEqualTo(expectedCorrectAnswers)
        return this
    }

    fun hasIncorrectAnswers(expectedIncorrectAnswers: Int): ExamResultUiSubject {
        incorrectAnswers().isEqualTo(expectedIncorrectAnswers)
        return this
    }

    fun hasTotalQuestions(expectedTotalQuestions: Int): ExamResultUiSubject {
        totalQuestions().isEqualTo(expectedTotalQuestions)
        return this
    }

    fun hasStatus(expectedStatus: ExamStatus): ExamResultUiSubject {
        status().isEqualTo(expectedStatus)
        return this
    }

    fun isValid(expectedValue: Boolean): ExamResultUiSubject {
        isValid().isEqualTo(expectedValue)
        return this
    }

    fun hasAnswers(expectedAnswers: List<AnswerResultUi>): ExamResultUiSubject {
        answers().isEqualTo(expectedAnswers)
        return this
    }

    fun hasCorrectBySubject(expected: Map<ExamSubject, Int>): ExamResultUiSubject {
        correctBySubject().isNotEmpty()
        correctBySubject().containsExactlyEntriesIn(expected)
        return this
    }

    fun hasCorrectBySubjectCategories(subjects: List<ExamSubject>): ExamResultUiSubject {
        correctBySubjectSubject().isNotNull()
        correctBySubjectSubject().isNotEmpty()
        correctBySubjectSubject().containsExactlyElementsIn(subjects)
        return this
    }

    private fun id() = check("id").that(actual?.id)
    private fun category() = check("category").that(actual?.category)
    private fun type() = check("type").that(actual?.type)
    private fun userId() = check("userId").that(actual?.userId)
    private fun correctAnswers() = check("correctAnswers").that(actual?.correctAnswers)
    private fun incorrectAnswers() = check("incorrectAnswers").that(actual?.incorrectAnswers)
    private fun totalQuestions() = check("totalQuestions").that(actual?.totalQuestions)
    private fun status() = check("status").that(actual?.status)
    private fun answers() = check("answers").that(actual?.answers)
    private fun isValid() = check("isValid").that(actual?.isValid())
    private fun correctBySubject() = check("correctBySubjectMap").that(actual?.correctBySubject)
    private fun correctBySubjectSubject() = check("correctBySubject.subject")
        .that(
            actual?.correctBySubject
            ?.map { it.key }
            ?.sortedBy { it.order }
        )

    companion object {
        fun assertThat(actual: ExamResultUi?): ExamResultUiSubject {
            return Truth.assertAbout(examResultUi()).that(actual)
        }

        private fun examResultUi(): Factory<ExamResultUiSubject, ExamResultUi> {
            return Factory { metadata: FailureMetadata, subject: ExamResultUi? ->
                ExamResultUiSubject(metadata, subject)
            }
        }
    }
}