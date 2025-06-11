package com.sergius.nautical.exams.ext.truth

import com.google.common.truth.FailureMetadata
import com.google.common.truth.Subject
import com.google.common.truth.Truth
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.SubjectWithStatistics

class SubjectWithStatisticsListSubject(
    metadata: FailureMetadata,
    subject: List<SubjectWithStatistics>?
): Subject(metadata, subject) {
    private var actual: List<SubjectWithStatistics>? = null
    private var actualCategory: ExamCategory? = null

    init {
        this.actual = subject
    }

    fun ofCategory(category: ExamCategory): SubjectWithStatisticsListSubject {
        actualCategory = category
        return this
    }

    fun isEmpty(): SubjectWithStatisticsListSubject {
        check("isEmpty for category '$actualCategory'").that(actual).isEmpty()
        return this
    }

    fun isNotEmpty(): SubjectWithStatisticsListSubject {
        check("isNotEmpty for category '$actualCategory'").that(actual).isNotEmpty()
        return this
    }

    companion object {
        fun assertThat(subjects: List<SubjectWithStatistics>?): SubjectWithStatisticsListSubject {
            return Truth.assertAbout(subjects()).that(subjects)
        }

        fun subjects(): Factory<SubjectWithStatisticsListSubject, List<SubjectWithStatistics>> {
            return Factory { metadata, subject -> SubjectWithStatisticsListSubject(metadata, subject) }
        }
    }
}