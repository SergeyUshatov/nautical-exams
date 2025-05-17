package com.sergius.nautical_exams.ext.truth

import com.google.common.truth.FailureMetadata
import com.google.common.truth.Subject
import com.google.common.truth.Truth
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamResult
import com.sergius.core.domain.exam.ExamResultType

class ExamResultSubject(
    metadata: FailureMetadata,
    subject: ExamResult?
) : Subject(metadata, subject) {
    private var actual: ExamResult? = null

    init {
        this.actual = subject
    }

    fun hasId(expectedId: String): ExamResultSubject {
        id().isEqualTo(expectedId)
        return this
    }

    fun hasCategory(expectedCategory: ExamCategory): ExamResultSubject {
        category().isEqualTo(expectedCategory)
        return this
    }

    fun hasType(expectedType: ExamResultType): ExamResultSubject {
        examType().isEqualTo(expectedType)
        return this
    }

    fun hasCreatedAt(expectedCreatedAt: Long): ExamResultSubject {
        createdAt().isAtLeast(expectedCreatedAt)
        return this
    }

    fun hasUserId(expectedUserId: String): ExamResultSubject {
        userId().isEqualTo(expectedUserId)
        return this
    }

    fun hasAnswersSize(expectedSize: Int): ExamResultSubject {
        answersSize().isEqualTo(expectedSize)
        return this
    }

    private fun id() = check("id").that(actual!!.id)
    private fun createdAt() = check("createdAt").that(actual!!.createdAt)
    private fun category() = check("category").that(actual!!.category)
    private fun examType() = check("examResultType").that(actual!!.type)
    private fun userId() = check("userId").that(actual!!.userId)
    private fun answersSize() = check("answers size").that(actual!!.answers.size)

    companion object {
        fun assertThat(examResult: ExamResult?): ExamResultSubject =
            Truth.assertAbout(examResults()).that(examResult)

        private fun examResults(): Factory<ExamResultSubject, ExamResult> =
            Factory { metadata, subject -> ExamResultSubject(metadata, subject) }
    }
}