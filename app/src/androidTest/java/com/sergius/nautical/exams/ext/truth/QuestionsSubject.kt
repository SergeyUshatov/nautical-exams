package com.sergius.nautical.exams.ext.truth

import com.google.common.truth.FailureMetadata
import com.google.common.truth.Subject
import com.google.common.truth.Truth
import com.sergius.core.domain.exam.Question

class QuestionsSubject(
    metadata: FailureMetadata,
    subject: List<Question>?
): Subject(metadata, subject)  {
    private var actual: List<Question>? = null

    init {
        this.actual = subject
    }

    fun isEmpty(): QuestionsSubject {
        check("isEmpty").that(actual).isEmpty()
        return this
    }

    fun isNotEmpty(): QuestionsSubject {
        check("isNotEmpty").that(actual).isNotEmpty()
        return this
    }

    fun hasSize(expectedSize: Int): QuestionsSubject {
        check("size").that(actual).hasSize(expectedSize)
        return this
    }

    companion object {
        fun assertThat(questions: List<Question>?): QuestionsSubject {
            return Truth.assertAbout(questions()).that(questions)
        }

        fun questions(): Factory<QuestionsSubject, List<Question>> {
            return Factory { metadata, subject -> QuestionsSubject(metadata, subject) }
        }
    }
}