package com.sergius.exam.truth.extension

import com.google.common.truth.FailureMetadata
import com.google.common.truth.Subject
import com.google.common.truth.Truth
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.SubjectWithStatistics

class SubjectWithStatisticsSubject(
    metadata: FailureMetadata,
    subject: SubjectWithStatistics?
) : Subject(metadata, subject) {
    private var actual: SubjectWithStatistics? = null

    init {
        this.actual = subject
    }

    fun hasId(expectedId: String): SubjectWithStatisticsSubject {
        id().isNotNull()
        id().isEqualTo(expectedId)
        return this
    }

    fun hasSubject(expectedSubject: ExamSubject): SubjectWithStatisticsSubject {
        subject().isNotNull()
        subject().isEqualTo(expectedSubject)
        return this
    }

    fun hasTotalQuestions(expectedTotalQuestions: Int): SubjectWithStatisticsSubject {
        totalQuestions().isNotNull()
        totalQuestions().isEqualTo(expectedTotalQuestions)
        return this
    }

    fun hasCorrectAnswers(expectedCorrectAnswers: Int): SubjectWithStatisticsSubject {
        correctAnswers().isNotNull()
        correctAnswers().isEqualTo(expectedCorrectAnswers)
        return this
    }

    fun hasIncorrectAnswers(expectedIncorrectAnswers: Int): SubjectWithStatisticsSubject {
        incorrectAnswers().isNotNull()
        incorrectAnswers().isEqualTo(expectedIncorrectAnswers)
        return this
    }

    fun hasUnansweredQuestions(expectedUnansweredQuestions: Int): SubjectWithStatisticsSubject {
        unansweredQuestions().isNotNull()
        unansweredQuestions().isEqualTo(expectedUnansweredQuestions)
        return this
    }

    fun hasCompletionPercentage(expectedCompletionPercentage: Int): SubjectWithStatisticsSubject {
        completionPercentage().isNotNull()
        completionPercentage().isEqualTo(expectedCompletionPercentage)
        return this
    }

    private fun id() = check("id").that(actual?.id)
    private fun subject() = check("subject").that(actual?.subject)
    private fun totalQuestions() = check("totalQuestions").that(actual?.totalQuestions)
    private fun correctAnswers() = check("correctAnswers").that(actual?.correctAnswers)
    private fun incorrectAnswers() = check("incorrectAnswers").that(actual?.incorrectAnswers)
    private fun unansweredQuestions() = check("unansweredQuestions").that(actual?.unansweredQuestions)
    private fun completionPercentage() = check("completionPercentage").that(actual?.completionPercentage)


    companion object {
        fun assertThat(subject: SubjectWithStatistics?): SubjectWithStatisticsSubject {
            return Truth.assertAbout(SubjectWithStatisticsSubject::subjectWithStatistics).that(subject)
        }

        private fun subjectWithStatistics(metadata: FailureMetadata, subject: SubjectWithStatistics?): SubjectWithStatisticsSubject {
            return SubjectWithStatisticsSubject(metadata, subject)
        }
    }
}