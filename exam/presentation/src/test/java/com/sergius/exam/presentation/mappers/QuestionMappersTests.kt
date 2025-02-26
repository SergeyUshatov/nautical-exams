package com.sergius.exam.presentation.mappers

import com.sergius.core.domain.exam.AnswerOption
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.Question
import com.sergius.core.domain.exam.QuestionOption
import com.sergius.exam.domain.QuestionOptionUiDto
import com.sergius.exam.domain.QuestionUiDto
import com.sergius.exam.truth.extension.AnswerSubject.Companion.assertThat
import com.sergius.exam.truth.extension.QuestionUiDtoSubject.Companion.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.util.stream.Stream

class QuestionMappersTests {

    val question = Question(
        id = "1",
        subject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE,
        question = "What is 2+2?",
        options = listOf(
            QuestionOption(id = "1", answerOption = AnswerOption.A, optionText = "option1", isCorrect = false),
            QuestionOption(id = "2", answerOption = AnswerOption.B, optionText = "option2", isCorrect = true)
        )
    )

    @Test
    fun `test question converted to QuestionUiDto`() {
        val expectedOptions = listOf(
            QuestionOptionUiDto(id = "1", answerOption = AnswerOption.A, optionText = "option1", isCorrect = false, selected = false),
            QuestionOptionUiDto(id = "2", answerOption = AnswerOption.B, optionText = "option2", isCorrect = true, selected = false)
        )

        val result = question.toQuestionUiDto()
        assertThat(result)
            .hasId(question.id!!)
            .hasSubject(question.subject)
            .hasQuestion(question.question)
            .hasOptions(expectedOptions)
    }

    @ParameterizedTest(name = "- {0}; expectedUserId: {2}; expected correct option: {3}")
    @MethodSource("testData")
    @DisplayName("test questionUiDto converted to answer")
    fun test(description: String, questionUiDto: QuestionUiDto, expectedUserId: String, expectedCorrectOption: AnswerOption?) {
        val result = questionUiDto.toAnswer()
        assertThat(result)
            .hasNoId()
            .hasNoExamId()
            .hasUserId(expectedUserId)
            .hasQuestionId(questionUiDto.id)
            .hasQuestionNumber(questionUiDto.questionNumber)
            .hasSelectedOption(questionUiDto.options.last().answerOption)

        if (expectedCorrectOption == null) {
            assertThat(result)
                .hasNoCorrectOption()
        } else {
            assertThat(result)
                .hasCorrectOption(questionUiDto.options.last().answerOption)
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

            val options = listOf(
                QuestionOptionUiDto(id = "1", answerOption = AnswerOption.A, optionText = "option1", isCorrect = false, selected = false),
                QuestionOptionUiDto(id = "2", answerOption = AnswerOption.B, optionText = "option2", isCorrect = true, selected = true)
            )
            val questionUiDtoWithBlankUserId = question.toQuestionUiDto()
                .copy(
                    questionNumber = 2,
                    options = options
                )

            val questionUiDtoWithoutUserId = question.toQuestionUiDto()
                .copy(
                    userId = null,
                    questionNumber = 2,
                    options = options
                )

            val questionUiDtoWithUserId = question.toQuestionUiDto()
                .copy(
                    userId = "1",
                    questionNumber = 2,
                    options = options
                )

            val questionUiDtoWithoutCorrectOption = question.toQuestionUiDto()
                .copy(
                    userId = "1",
                    questionNumber = 2,
                    options = listOf(
                        QuestionOptionUiDto(
                            id = "1",
                            answerOption = AnswerOption.A,
                            optionText = "option1",
                            isCorrect = false,
                            selected = false
                        ),
                        QuestionOptionUiDto(
                            id = "2",
                            answerOption = AnswerOption.B,
                            optionText = "option2",
                            isCorrect = false,
                            selected = true
                        )
                    )
                )
            return Stream.of(
                Arguments.of("questionUiDto With Blank UserId", questionUiDtoWithBlankUserId, "unknown", AnswerOption.B),
                Arguments.of("questionUiDto Without UserId", questionUiDtoWithoutUserId, "unknown", AnswerOption.B),
                Arguments.of("questionUiDto With UserId", questionUiDtoWithUserId, questionUiDtoWithUserId.userId, AnswerOption.B),
                Arguments.of(
                    "questionUiDto Without Correct Option",
                    questionUiDtoWithoutCorrectOption,
                    questionUiDtoWithoutCorrectOption.userId,
                    null
                ),
            )
        }
    }

}