package com.sergius.exam.truth.extension

import com.google.common.truth.FailureMetadata
import com.google.common.truth.Subject
import com.google.common.truth.Truth
import com.sergius.core.domain.exam.AnswerOption
import com.sergius.exam.domain.AnswerResultUi
import com.sergius.exam.domain.QuestionUiDto

class AnswerResultUiSubject(
    metadata: FailureMetadata,
    subject: AnswerResultUi?
) : Subject(metadata, subject) {
    private var actual: AnswerResultUi? = null

    init {
        this.actual = subject
    }

    fun hasId(expectedId: String): AnswerResultUiSubject {
        id().isNotNull()
        id().isEqualTo(expectedId)
        return this
    }

    fun hasBlankId(): AnswerResultUiSubject {
        id().isNotNull()
        id().isEqualTo("")
        return this
    }

    fun hasQuestionId(expectedId: String): AnswerResultUiSubject {
        questionId().isNotNull()
        questionId().isEqualTo(expectedId)
        return this
    }

    fun hasQuestionNumber(expectedId: Int): AnswerResultUiSubject {
        questionNumber().isNotNull()
        questionNumber().isEqualTo(expectedId)
        return this
    }

    fun hasSelectedOption(expectedOption: AnswerOption): AnswerResultUiSubject {
        selectedOption().isNotNull()
        selectedOption().isEqualTo(expectedOption)
        return this
    }

    fun hasCorrectOption(expectedOption: AnswerOption): AnswerResultUiSubject {
        correctOption().isNotNull()
        correctOption().isEqualTo(expectedOption)
        return this
    }

    fun hasIsCorrect(expectedValue: Boolean): AnswerResultUiSubject {
        isCorrect().isNotNull()
        isCorrect().isEqualTo(expectedValue)
        return this
    }

    fun hasExamId(expectedExamId: String): AnswerResultUiSubject {
        examResultId().isNotNull()
        examResultId().isEqualTo(expectedExamId)
        return this
    }

    fun hasQuestion(expectedQuestion: QuestionUiDto): AnswerResultUiSubject {
        question().isNotNull()
        question().isEqualTo(expectedQuestion)
        return this
    }

    fun hasNoQuestion(): AnswerResultUiSubject {
        question().isNull()
        return this
    }

    private fun id() = check("id").that(actual?.id)
    private fun question() = check("question").that(actual?.question)
    private fun questionId() = check("questionId").that(actual?.questionId)
    private fun questionNumber() = check("questionNumber").that(actual?.questionNumber)
    private fun correctOption() = check("correctOption").that(actual?.correctOption)
    private fun selectedOption() = check("selectedOption").that(actual?.selectedOption)
    private fun isCorrect() = check("isCorrect").that(actual?.isCorrect)
    private fun examResultId() = check("examResultId").that(actual?.examResultId)

    companion object {
        fun assertThat(answerResultUi: AnswerResultUi?): AnswerResultUiSubject {
            return Truth.assertAbout(answerResultUi()).that(answerResultUi)
        }

        private fun answerResultUi(): Factory<AnswerResultUiSubject, AnswerResultUi> {
            return Factory { metadata: FailureMetadata, subject: AnswerResultUi? ->
                AnswerResultUiSubject(metadata, subject)
            }
        }
    }
}