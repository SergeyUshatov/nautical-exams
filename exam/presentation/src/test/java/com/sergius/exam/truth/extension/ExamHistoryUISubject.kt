package com.sergius.exam.truth.extension

import com.google.common.truth.FailureMetadata
import com.google.common.truth.Subject
import com.google.common.truth.Truth
import com.sergius.core.domain.exam.ExamStatus
import com.sergius.exam.domain.ExamHistoryUI

class ExamHistoryUISubject(
    metadata: FailureMetadata,
    subject: ExamHistoryUI?
): Subject(metadata, subject) {
    private var actual: ExamHistoryUI? = null

    init {
        this.actual = subject
    }

    fun hasId(expectedId: String): ExamHistoryUISubject {
        id().isNotNull()
        id().isEqualTo(expectedId)
        return this
    }

    fun hasCorrectAnswers(expectedCorrectAnswers: Int): ExamHistoryUISubject {
        correctAnswers().isNotNull()
        correctAnswers().isEqualTo(expectedCorrectAnswers)
        return this
    }

    fun hasTotalQuestions(expectedTotalQuestions: Int): ExamHistoryUISubject {
        totalQuestions().isNotNull()
        totalQuestions().isEqualTo(expectedTotalQuestions)
        return this
    }

    fun hasDate(expectedDate: String): ExamHistoryUISubject {
        date().isNotNull()
        date().isEqualTo(expectedDate)
        return this
    }

    fun hasStatus(expectedStatus: ExamStatus): ExamHistoryUISubject {
        status().isNotNull()
        status().isEqualTo(expectedStatus)
        return this
    }

    fun hasOnClick(): ExamHistoryUISubject {
        onClick().isNotNull()
        return this

    }

    private fun id() = check("id").that(actual?.id)
    private fun date() = check("date").that(actual?.date)
    private fun status() = check("status").that(actual?.status)
    private fun correctAnswers() = check("correctAnswers").that(actual?.correctAnswers)
    private fun totalQuestions() = check("totalQuestions").that(actual?.totalQuestions)
    private fun onClick() = check("onClick").that(actual?.onClick)

    companion object {
        fun assertThat(actual: ExamHistoryUI?): ExamHistoryUISubject {
            return Truth.assertAbout(examHistoryUI()).that(actual)
        }

        fun examHistoryUI(): Factory<ExamHistoryUISubject, ExamHistoryUI> {
            return Factory { metadata: FailureMetadata, subject: ExamHistoryUI? -> ExamHistoryUISubject(metadata, subject) }
        }
    }

}