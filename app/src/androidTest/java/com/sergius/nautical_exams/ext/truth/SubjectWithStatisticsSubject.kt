package com.sergius.nautical_exams.ext.truth

import com.google.common.truth.FailureMetadata
import com.google.common.truth.Subject
import com.google.common.truth.Truth
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.SubjectWithStatistics

class SubjectWithStatisticsSubject(
    metadata: FailureMetadata,
    subject: SubjectWithStatistics?
) : Subject(metadata, subject
) {
    private var actual: SubjectWithStatistics? = null

    init {
        this.actual = subject
    }

    fun hasSubject(subjectId: ExamSubject): SubjectWithStatisticsSubject {
        subject().isEqualTo(subjectId)
        return this
    }

    fun hasCorrectAnswers(expectedCorrectAnswers: Int): SubjectWithStatisticsSubject {
        correctAnswers().isEqualTo(expectedCorrectAnswers)
        return this
    }

    fun hasIncorrectAnswers(expectedIncorrectAnswers: Int): SubjectWithStatisticsSubject {
        incorrectAnswers().isEqualTo(expectedIncorrectAnswers)
        return this
    }

    fun hasTotalQuestionsGreaterThan(expectedTotalQuestions: Int): SubjectWithStatisticsSubject {
        totalQuestions().isGreaterThan(expectedTotalQuestions)
        return this
    }

    fun hasUnansweredQuestions(expectedUnansweredQuestions: Int): SubjectWithStatisticsSubject {
        unansweredQuestions().isEqualTo(expectedUnansweredQuestions)
        return this
    }

    fun hasCompletionPercentage(expectedCompletionPercentage: Int): SubjectWithStatisticsSubject {
        completionPercentage().isEqualTo(expectedCompletionPercentage)
        return this
    }

    private fun subject() = check("subject").that(actual!!.subject)
    private fun totalQuestions() = check("totalQuestions").that(actual!!.totalQuestions)
    private fun correctAnswers() = check("correctAnswers").that(actual!!.correctAnswers)
    private fun incorrectAnswers() = check("incorrectAnswers").that(actual!!.incorrectAnswers)
    private fun unansweredQuestions() = check("unansweredQuestions").that(actual!!.unansweredQuestions)
    private fun completionPercentage() = check("completionPercentage").that(actual!!.completionPercentage)

    companion object {
        fun assertThat(subject: SubjectWithStatistics?): SubjectWithStatisticsSubject {
            return Truth.assertAbout(subjects()).that(subject)
        }

        fun subjects(): Factory<SubjectWithStatisticsSubject, SubjectWithStatistics> {
            return Factory { metadata, subject -> SubjectWithStatisticsSubject(metadata, subject) }
        }
    }
}