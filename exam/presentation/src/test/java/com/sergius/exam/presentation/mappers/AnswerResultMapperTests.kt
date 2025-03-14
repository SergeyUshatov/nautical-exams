package com.sergius.exam.presentation.mappers

import com.sergius.core.domain.exam.AnswerDetails
import com.sergius.core.domain.exam.AnswerOption
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.Question
import com.sergius.core.domain.exam.QuestionOption
import com.sergius.exam.domain.QuestionUiDto
import com.sergius.exam.truth.extension.AnswerResultUiSubject.Companion.assertThat
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.util.stream.Stream

class AnswerResultMapperTests {

    @ParameterizedTest(name = "- {0}; expected result id: {2}; expected question: {3}")
    @MethodSource("testData")
    fun `test answer details converted to answer result ui`(
        description: String,
        answerDetails: AnswerDetails,
        expectedResultId: String?,
        expectedQuestion: QuestionUiDto?
    ) {
        val result = answerDetails.toAnswerResultUi()
        assertThat(result)
            .hasQuestionId(answerDetails.questionId)
            .hasQuestionNumber(answerDetails.questionNumber)
            .hasSelectedOption(answerDetails.selectedOption!!)
            .hasCorrectOption(answerDetails.correctOption!!)
            .hasIsCorrect(answerDetails.correctOption == answerDetails.selectedOption)
            .hasExamId(answerDetails.examResultId!!)

        if (expectedResultId == null) {
            assertThat(result).hasBlankId()
        } else {
            assertThat(result).hasId(expectedResultId)
        }

        if (expectedQuestion == null) {
            assertThat(result).hasNoQuestion()
        } else {
            assertThat(result).hasQuestion(expectedQuestion)
        }
    }

    companion object {
        @JvmStatic
        fun testData(): Stream<Arguments> {
            val question = Question(
                id = "1",
                subject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE,
                question = "What is 2+2?",
                options = listOf(
                    QuestionOption(id = "1", answerOption = AnswerOption.A, optionText = "option1", isCorrect = false),
                    QuestionOption(id = "2", answerOption = AnswerOption.B, optionText = "option2", isCorrect = true)
                )
            )
            val answerDetails = AnswerDetails(
                id = "1",
                questionId = "1",
                questionNumber = 1,
                question = question,
                selectedOption = AnswerOption.A,
                correctOption = AnswerOption.B,
                isCorrect = false,
                examResultId = "123"
            )

            val answerDetailsIdIsNull = AnswerDetails(
                id = null,
                questionId = "1",
                questionNumber = 1,
                question = question,
                selectedOption = AnswerOption.A,
                correctOption = AnswerOption.B,
                isCorrect = false,
                examResultId = "123"
            )

            val answerDetailsQuestionIsNull = AnswerDetails(
                id = "1",
                questionId = "1",
                questionNumber = 1,
                question = null,
                selectedOption = AnswerOption.A,
                correctOption = AnswerOption.B,
                isCorrect = false,
                examResultId = "123"
            )

            return Stream.of(
                Arguments.of("Test 1", answerDetails, answerDetails.id, question.toQuestionUiDto()),
                Arguments.of("Test 2", answerDetailsIdIsNull, null, question.toQuestionUiDto()),
                Arguments.of("Test 3", answerDetailsQuestionIsNull, answerDetailsQuestionIsNull.id, null),
            )
        }
    }
}