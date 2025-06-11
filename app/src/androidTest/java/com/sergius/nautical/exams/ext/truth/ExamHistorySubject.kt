package com.sergius.nautical.exams.ext.truth

import com.google.common.truth.FailureMetadata
import com.google.common.truth.Subject
import com.google.common.truth.Truth
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamHistory

class ExamHistorySubject(
    metadata: FailureMetadata,
    subject: ExamHistory?
) : Subject(metadata, subject
) {
    private var actual: ExamHistory? = null

    init {
        this.actual = subject
    }

    fun hasId(): ExamHistorySubject {
        id().isNotEmpty()
        return this
    }

    fun hasDate(): ExamHistorySubject {
        date().isGreaterThan(0)
        return this
    }

    fun hasCategory(expectedCategory: ExamCategory): ExamHistorySubject {
        category().isEqualTo(expectedCategory)
        return this
    }

    fun hasTotalQuestions(expectedTotal: Int): ExamHistorySubject {
        totalQuestions().isEqualTo(expectedTotal)
        return this
    }

    fun hasCorrectAnswers(expectedCorrectAnswers: Int): ExamHistorySubject {
        correctAnswers().isEqualTo(expectedCorrectAnswers)
        return this
    }

    private fun id() = check("id").that(actual?.id)
    private fun date() = check("date").that(actual?.date)
    private fun category() = check("category").that(actual?.category)
    private fun totalQuestions() = check("totalQuestions").that(actual?.totalQuestions)
    private fun correctAnswers() = check("correctAnswers").that(actual?.correctAnswers)

    companion object {
        fun assertThat(subject: ExamHistory?): ExamHistorySubject =
            Truth.assertAbout(history()).that(subject)

        private fun history(): Factory<ExamHistorySubject, ExamHistory> =
            Factory { metadata, subject -> ExamHistorySubject(metadata, subject) }
    }
}