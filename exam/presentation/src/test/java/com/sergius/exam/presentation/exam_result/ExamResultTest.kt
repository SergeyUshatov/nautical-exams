package com.sergius.exam.presentation.exam_result

import androidx.compose.animation.scaleOut
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamCategorySubjects
import com.sergius.core.domain.exam.ExamMaxMistakes
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamResult
import com.sergius.core.domain.exam.ExamResultType
import com.sergius.core.domain.exam.ExamStatus
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.Question
import com.sergius.core.domain.exam.correctBySubject
import com.sergius.exam.fakes.ExamRepositoryFake
import com.sergius.exam.generators.generateCorrectAnswers
import com.sergius.exam.generators.generateExamResult
import com.sergius.exam.generators.generateIncorrectAnswers
import com.sergius.exam.presentation.mappers.toExamResultUi
import com.sergius.exam.truth.extension.ExamResultUiSubject
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.EnumSource
import org.junit.jupiter.params.provider.MethodSource
import java.util.UUID

class ExamResultTest {

    private var examRepo: ExamRepository = ExamRepositoryFake()

    @BeforeEach
    fun setup() {
        runBlocking {
            examRepo.syncQuestions()
        }
    }

    @ParameterizedTest
    @EnumSource(value = ExamCategory::class, names = ["UNDEFINED"], mode = EnumSource.Mode.EXCLUDE)
    fun `test exam result has status Failed when total mistakes not exceeded`(category: ExamCategory) = runTest {
        val expectedSubjectCategories = expectedSubjectCategories(category)
        val totalMaxMistakes = examTotalMaxMistakes(category)

        val questionsByCategory = examRepo.getExamQuestionsByCategory(category)
        val limitedMistakesQuestions = limitedMistakesQuestions(questionsByCategory, category)

        val questionsForIncorrectAnswer = questionsForIncorrectAnswer(questionsByCategory, limitedMistakesQuestions, totalMaxMistakes + 1)
        val questionsForCorrectAnswer = questionsByCategory.minus(questionsForIncorrectAnswer)

        val examResultId = UUID.randomUUID().toString()
        val incorrectAnswers = generateIncorrectAnswers(questions = questionsForIncorrectAnswer, examResultId = examResultId)
        val correctAnswers = generateCorrectAnswers(questions = questionsForCorrectAnswer, examResultId = examResultId)

        val examResult = generateExamResult(
            id = examResultId,
            userId = "1",
            category = category,
            type = ExamResultType.Simulation,
            answers = incorrectAnswers + correctAnswers
        )

        assertExamResultUI(
            examResult = examResult,
            expectedStatus =  ExamStatus.Failed,
            expectedTotalQuestions = questionsByCategory,
            expectedQuestionsForCorrectAnswer = questionsForCorrectAnswer,
            expectedQuestionsForIncorrectAnswer = questionsForIncorrectAnswer,
            expectedSubjectCategories = expectedSubjectCategories,
        )
    }

    @ParameterizedTest
    @EnumSource(value = ExamCategory::class, names = ["UNDEFINED"], mode = EnumSource.Mode.EXCLUDE)
    fun `test exam result has status Fail when total mistakes not exceeded`(category: ExamCategory) = runTest {
        val expectedSubjectCategories = expectedSubjectCategories(category)
        val totalMaxMistakes = examTotalMaxMistakes(category)

        val questionsByCategory = examRepo.getExamQuestionsByCategory(category)
        val limitedMistakesQuestions = limitedMistakesQuestions(questionsByCategory, category)

        val questionsForIncorrectAnswer = questionsForIncorrectAnswer(questionsByCategory, limitedMistakesQuestions, totalMaxMistakes)
        val questionsForCorrectAnswer = questionsByCategory.minus(questionsForIncorrectAnswer)

        val examResultId = UUID.randomUUID().toString()
        val incorrectAnswers = generateIncorrectAnswers(questions = questionsForIncorrectAnswer, examResultId = examResultId)
        val correctAnswers = generateCorrectAnswers(questions = questionsForCorrectAnswer, examResultId = examResultId)

        val examResult = generateExamResult(
            id = examResultId,
            userId = "1",
            category = category,
            type = ExamResultType.Simulation,
            answers = incorrectAnswers + correctAnswers
        )

        assertExamResultUI(
            examResult = examResult,
            expectedStatus =  ExamStatus.Passed,
            expectedTotalQuestions = questionsByCategory,
            expectedQuestionsForCorrectAnswer = questionsForCorrectAnswer,
            expectedQuestionsForIncorrectAnswer = questionsForIncorrectAnswer,
            expectedSubjectCategories = expectedSubjectCategories,
        )
    }

    @ParameterizedTest
    @EnumSource(value = ExamCategory::class, names = ["UNDEFINED"], mode = EnumSource.Mode.EXCLUDE)
    fun `test exam result has status Passed when all questions correct`(category: ExamCategory) = runTest {
        val expectedSubjectCategories = expectedSubjectCategories(category)
        val questionsByCategory = examRepo.getExamQuestionsByCategory(category)
        val examResultId = UUID.randomUUID().toString()

        val examResult = generateExamResult(
            id = examResultId,
            userId = "1",
            category = category,
            type = ExamResultType.Simulation,
            answers = generateCorrectAnswers(questions = questionsByCategory, examResultId = examResultId)
        )

        assertExamResultUI(
            examResult = examResult,
            expectedStatus =  ExamStatus.Passed,
            expectedTotalQuestions = questionsByCategory,
            expectedQuestionsForCorrectAnswer = questionsByCategory,
            expectedQuestionsForIncorrectAnswer = emptyList(),
            expectedSubjectCategories = expectedSubjectCategories,
        )
    }

    @ParameterizedTest
    @MethodSource("examResultPassedData")
    fun `test exam result status is Passed when mistakes by subject not exceeds max defined`(
        category: ExamCategory,
        subject: ExamSubject,
        expectedMistakes: Int
    ) = runTest {
        testExamResultStatusDependingOnMistakesBySubjectMaxDefined(category, subject, expectedMistakes)
    }

    @ParameterizedTest
    @MethodSource("examResultFailedData")
    fun `test exam result status is Failed when mistakes by subject exceeds max defined`(
        category: ExamCategory,
        subject: ExamSubject,
        expectedMistakes: Int
    ) = runTest {
        testExamResultStatusDependingOnMistakesBySubjectMaxDefined(category, subject, expectedMistakes)
    }

    private fun assertExamResultUI(
        examResult: ExamResult,
        expectedTotalQuestions: List<Question>,
        expectedQuestionsForCorrectAnswer: List<Question>,
        expectedQuestionsForIncorrectAnswer: List<Question>,
        expectedSubjectCategories: List<ExamSubject>,
        expectedStatus: ExamStatus,
    ) {
        ExamResultUiSubject.assertThat(examResult.toExamResultUi())
            .hasId(examResult.id!!)
            .isValid(true)
            .hasStatus(expectedStatus)
            .hasCategory(examResult.category)
            .hasType(ExamResultType.Simulation)
            .hasTotalQuestions(expectedTotalQuestions.size)
            .hasCorrectAnswers(expectedQuestionsForCorrectAnswer.size)
            .hasIncorrectAnswers(expectedQuestionsForIncorrectAnswer.size)
            .hasCorrectBySubject(examResult.correctBySubject())
            .hasCorrectBySubjectCategories(expectedSubjectCategories)
    }

    private suspend fun testExamResultStatusDependingOnMistakesBySubjectMaxDefined(
        category: ExamCategory,
        subject: ExamSubject,
        expectedMistakes: Int
    ) {
        val expectedSubjectCategories = expectedSubjectCategories(category)

        val questionsByCategory = examRepo.getExamQuestionsByCategory(category)
        val questionsToIncorrectAnswers = questionsByCategory
            .filter { it.subject == subject }
            .take(expectedMistakes)
        val questionsToCorrectAnswers = questionsByCategory.minus(questionsToIncorrectAnswers)

        val examResultId = UUID.randomUUID().toString()
        val correctAnswers = generateCorrectAnswers(
            questions = questionsToCorrectAnswers,
            examResultId = examResultId
        )

        val incorrectAnswers = generateIncorrectAnswers(
            questions = questionsToIncorrectAnswers,
            examResultId = examResultId
        )

        val examResult = generateExamResult(
            id = examResultId,
            userId = "1",
            category = category,
            type = ExamResultType.Simulation,
            answers = correctAnswers + incorrectAnswers
        )

        val expectedStatus = if (expectedMistakes <= subject.maxMistakes) ExamStatus.Passed else ExamStatus.Failed

        assertExamResultUI(
            examResult = examResult,
            expectedStatus =  expectedStatus,
            expectedTotalQuestions = questionsByCategory,
            expectedQuestionsForCorrectAnswer = questionsByCategory - questionsToIncorrectAnswers,
            expectedQuestionsForIncorrectAnswer = questionsToIncorrectAnswers,
            expectedSubjectCategories = expectedSubjectCategories,
        )
    }

    private fun questionsForIncorrectAnswer(
        questionsByCategory: List<Question>,
        limitedMistakesQuestions: List<Question>,
        takeAmount: Int
    ) = questionsByCategory
        .minus(limitedMistakesQuestions)
        .take(takeAmount)

    private fun limitedMistakesQuestions(
        questionsByCategory: List<Question>,
        category: ExamCategory
    ) = questionsByCategory.filter {
        it.subject in subjectsWithLimitedMistakes
            .filter { it.key == category }
            .values
            .flatten()
    }

    private fun examTotalMaxMistakes(category: ExamCategory) = ExamMaxMistakes.entries
        .first { it.name == category.name }
        .maxMistakes

    private fun expectedSubjectCategories(category: ExamCategory) = ExamCategorySubjects.entries
        .first { it.name == category.name }
        .subjects

    companion object {
        val subjectsWithLimitedMistakes = mapOf(
            ExamCategory.PNB to listOf(
                ExamSubject.PNB_PER_REGULATIONS,
                ExamSubject.PNB_PER_INTERNATIONAL_REGULATIONS_PREVENTING_COLLISIONS
            ),
            ExamCategory.PER to listOf(
                ExamSubject.PNB_PER_REGULATIONS,
                ExamSubject.PNB_PER_INTERNATIONAL_REGULATIONS_PREVENTING_COLLISIONS,
                ExamSubject.PER_NAVIGATION_CHART
            ),
            ExamCategory.PER_REDUCED to listOf(
                ExamSubject.PER_NAVIGATION_CHART,
            ),
            ExamCategory.PY to listOf(
                ExamSubject.PY_NAVIGATION_THEORY,
                ExamSubject.PY_NAVIGATION_CHART
            ),
            ExamCategory.CY to listOf(
                ExamSubject.CY_NAVIGATION_THEORY,
                ExamSubject.CY_NAVIGATION_CALCULATIONS
            ),
        )

        @JvmStatic
        fun examResultPassedData() = subjectsWithLimitedMistakes
            .map { entry ->
                entry.value.map {
                    Arguments.of(entry.key, it, it.maxMistakes)

                }
            }
            .flatten().stream()

        @JvmStatic
        fun examResultFailedData() = subjectsWithLimitedMistakes
            .map { entry ->
                entry.value.map {
                    Arguments.of(entry.key, it, it.maxMistakes + 1)
                }
            }
            .flatten().stream()
    }
}