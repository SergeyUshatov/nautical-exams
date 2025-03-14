package com.sergius.exam.truth.extension

import com.google.common.truth.FailureMetadata
import com.google.common.truth.Subject
import com.google.common.truth.Truth
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.exam.domain.QuestionOptionUiDto
import com.sergius.exam.domain.QuestionUiDto

class QuestionUiDtoSubject(
    metadata: FailureMetadata,
    subject: QuestionUiDto?,
) : Subject(metadata, subject) {
    private var actual: QuestionUiDto? = null

    init {
        this.actual = subject
    }

    fun hasId(expectedId: String): QuestionUiDtoSubject {
        id().isNotNull()
        id().isEqualTo(expectedId)
        return this
    }

    fun hasSubject(expectedSubject: ExamSubject): QuestionUiDtoSubject {
        subject().isNotNull()
        subject().isEqualTo(expectedSubject)
        return this
    }

    fun hasQuestion(expectedQuestion: String): QuestionUiDtoSubject {
        question().isNotNull()
        question().isEqualTo(expectedQuestion)
        return this
    }

    fun hasOptions(expectedOptions: List<QuestionOptionUiDto>): QuestionUiDtoSubject {
        options().containsExactlyElementsIn(expectedOptions)
        return this
    }

    private fun options() = check("options").that(actual!!.options)

    private fun id() = check("id").that(actual!!.id)

    private fun subject() = check("subject").that(actual!!.subject)

    private fun question() = check("question").that(actual!!.question)

    companion object {
        fun assertThat(questionUIDto: QuestionUiDto?): QuestionUiDtoSubject {
            return Truth.assertAbout(questionUIDto()).that(questionUIDto)
        }

        fun questionUIDto(): Factory<QuestionUiDtoSubject, QuestionUiDto> {
            return Factory { metadata: FailureMetadata, subject: QuestionUiDto? ->
                QuestionUiDtoSubject(metadata, subject)
            }
        }
    }
}