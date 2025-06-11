package com.sergius.nautical.exams.ext.truth

import com.google.common.truth.FailureMetadata
import com.google.common.truth.Subject
import com.google.common.truth.Truth
import com.sergius.core.domain.exam.ExamHistory

class ExamsHistoryListSubject(
    metadata: FailureMetadata,
    subject: List<ExamHistory>?
) : Subject(metadata, subject) {
    private var actual: List<ExamHistory>? = null

    init {
        this.actual = subject
    }

    fun isEmpty(): ExamsHistoryListSubject {
        check("isEmpty").that(actual).isEmpty()
        return this
    }

    fun isNotEmpty(): ExamsHistoryListSubject {
        check("isNotEmpty").that(actual).isNotEmpty()
        return this
    }

    fun hasSize(itemsCount: Int): ExamsHistoryListSubject {
        check("hasSize").that(actual).hasSize(itemsCount)
        return this
    }

    companion object {
        fun assertThat(subject: List<ExamHistory>?): ExamsHistoryListSubject =
            Truth.assertAbout(historyList()).that(subject)

        private fun historyList(): Factory<ExamsHistoryListSubject, List<ExamHistory>> =
            Factory { metadata, subject -> ExamsHistoryListSubject(metadata, subject) }
    }
}