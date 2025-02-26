package com.sergius.exam.truth.extension

import com.google.common.truth.ComparableSubject
import com.google.common.truth.FailureMetadata
import com.google.common.truth.Subject
import com.google.common.truth.Truth
import com.sergius.exam.domain.QuestionOptionUiDto

class QuestionOptionUiDtoSubject(
    metadata: FailureMetadata,
    subject: QuestionOptionUiDto?
) : Subject(metadata, subject) {
    private var actual: QuestionOptionUiDto? = null

    init {
        this.actual = subject
    }

    fun hasId(expectedId: String): QuestionOptionUiDtoSubject {
        id().isNotNull()
        id().isEqualTo(expectedId)
        return this
    }

    private fun id(): ComparableSubject<String> {
        return check("id").that(actual!!.id)
    }

    companion object {
        fun assertThat(questionOptionUiDto: QuestionOptionUiDto?): QuestionOptionUiDtoSubject {
            return Truth.assertAbout(questionOptionUiDto()).that(questionOptionUiDto)
        }

        fun questionOptionUiDto(): Factory<QuestionOptionUiDtoSubject, QuestionOptionUiDto> {
            return Factory { metadata: FailureMetadata, subject: QuestionOptionUiDto? ->
                QuestionOptionUiDtoSubject(metadata, subject)
            }
        }
    }
}