package com.sergius.exam.truth.extension

import com.google.common.truth.FailureMetadata
import com.google.common.truth.Subject
import com.google.common.truth.Truth
import com.sergius.core.domain.exam.SubjectWithStatistics
import com.sergius.exam.domain.ExamSubjectStatisticsUi

class ExamSubjectStatisticsUiSubject(
    metadata: FailureMetadata,
    subject: ExamSubjectStatisticsUi?
) : Subject(metadata, subject) {
    private var actual: ExamSubjectStatisticsUi? = null

    init {
        this.actual = subject
    }

    fun hasSubjectStatistics(expectedStatistics: SubjectWithStatistics): ExamSubjectStatisticsUiSubject {
        subjectStat().isNotNull()
        subjectStat().isEqualTo(expectedStatistics)
        return this
    }

    fun hasOnClick(expectedFunction: () -> Unit): ExamSubjectStatisticsUiSubject {
        onClick().isNotNull()
        onClick().isEqualTo(expectedFunction)
        return this
    }

    private fun subjectStat() = check("subjectWithStats").that(actual?.subjectWithStats)
    private fun onClick() = check("onClick").that(actual?.onClick)


    companion object {
        fun assertThat(subject: ExamSubjectStatisticsUi?): ExamSubjectStatisticsUiSubject {
            return Truth.assertAbout(ExamSubjectStatisticsUiSubject::examSubjectStatisticsUi).that(subject)
        }

        private fun examSubjectStatisticsUi(metadata: FailureMetadata, subject: ExamSubjectStatisticsUi?): ExamSubjectStatisticsUiSubject {
            return ExamSubjectStatisticsUiSubject(metadata, subject)
        }
    }
}