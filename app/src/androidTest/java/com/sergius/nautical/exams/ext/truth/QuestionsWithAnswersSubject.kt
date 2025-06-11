package com.sergius.nautical.exams.ext.truth

import com.google.common.truth.FailureMetadata
import com.google.common.truth.Subject
import com.google.common.truth.Truth
import com.sergius.core.domain.exam.QuestionAndAnswer

class QuestionsWithAnswersSubject(
    metadata: FailureMetadata,
    subject: List<QuestionAndAnswer>?
): Subject(metadata, subject) {
    private var actual: List<QuestionAndAnswer>? = null

    init {
        this.actual = subject
    }

    fun isEmpty(): QuestionsWithAnswersSubject {
        check("isEmpty").that(actual).isEmpty()
        return this
    }

    fun isNotEmpty(): QuestionsWithAnswersSubject {
        check("isNotEmpty").that(actual).isNotEmpty()
        return this
    }

    companion object {
        fun assertThat(questions: List<QuestionAndAnswer>?): QuestionsWithAnswersSubject {
            return Truth.assertAbout(questions()).that(questions)
        }

        fun questions(): Factory<QuestionsWithAnswersSubject, List<QuestionAndAnswer>> {
            return Factory { metadata, subject -> QuestionsWithAnswersSubject(metadata, subject) }
        }
    }

}