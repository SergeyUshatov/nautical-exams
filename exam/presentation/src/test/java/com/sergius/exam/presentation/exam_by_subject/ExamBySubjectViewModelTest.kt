package com.sergius.exam.presentation.exam_by_subject

import com.sergius.common.test.MainCoroutineExtension
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.exam.AnswerOption
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.Question
import com.sergius.core.domain.exam.QuestionOption
import com.sergius.core.domain.exam.User
import com.sergius.core.domain.util.ResultState
import com.sergius.exam.presentation.mappers.toQuestionNumberUiDto
import com.sergius.exam.presentation.mappers.toQuestionUiDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(MainCoroutineExtension::class)
class ExamBySubjectViewModelTest {

    private var examRepo: ExamRepository = mockk(relaxed = true)
    private var appSettings: AppSettings = mockk()

    private lateinit var viewmodel: ExamBySubjectViewModel

    private val testSubject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE
    private val testListOfQuestion = listOf(
        Question(
            id = "1",
            question = "test",
            subject = testSubject,
            options = listOf(
                QuestionOption(id = "1", answerOption = AnswerOption.A, optionText = "test", isCorrect = true),
                QuestionOption(id = "2", answerOption = AnswerOption.B, optionText = "test", isCorrect = false),
            )
        ),
        Question(
            id = "2",
            question = "test2",
            subject = testSubject,
            options = listOf(
                QuestionOption(id = "3", answerOption = AnswerOption.A, optionText = "test", isCorrect = true),
                QuestionOption(id = "4", answerOption = AnswerOption.B, optionText = "test", isCorrect = false),
            )
        )
    )

    @BeforeEach
    fun setup() {
        coEvery { appSettings.getCurrentUserId() } returns "1"
        coEvery { appSettings.getSelectedCategory() } returns ExamCategory.PER
        coEvery { examRepo.getUserByExternalId("1") } returns User(id = "1", externalId = "1")
        viewmodel = ExamBySubjectViewModel(examRepo, appSettings)
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `test question numbers list is set`() = runTest {
        coEvery { examRepo.getQuestionsBySubject(testSubject) } returns testListOfQuestion

        viewmodel.updateMode(ExamSubMode.ALL_QUESTIONS.name)
        viewmodel.updateSubject(testSubject.title)
        advanceUntilIdle()

        val expectedNumbers = testListOfQuestion
            .map { it.toQuestionUiDto().copy(questionNumber = testListOfQuestion.indexOf(it) + 1) }
            .map { it.toQuestionNumberUiDto().questionNumber }
            .toList()
        val actual = viewmodel.questionsNumbers.map { it.questionNumber }
        assertEquals(actual, expectedNumbers)
    }

    @Test
    fun `test current question is set`() = runTest {
        coEvery { examRepo.getQuestionsBySubject(testSubject) } returns testListOfQuestion

        viewmodel.updateMode(ExamSubMode.ALL_QUESTIONS.name)
        viewmodel.updateSubject(testSubject.title)

        advanceUntilIdle()
        val actualQuestion = viewmodel.currentQuestion.value
        val expectedQuestion = testListOfQuestion.first()

        assertEquals(actualQuestion.id, expectedQuestion.id)
    }

    @Test
    fun `test current question is set to next question`() = runTest {
        coEvery { examRepo.getQuestionsBySubject(testSubject) } returns testListOfQuestion

        viewmodel.updateMode(ExamSubMode.ALL_QUESTIONS.name)
        viewmodel.updateSubject(testSubject.title)
        advanceUntilIdle()

        viewmodel.proceedToTheNextQuestion()
        advanceUntilIdle()

        val actualQuestion = viewmodel.currentQuestion.value
        val expectedQuestion = testListOfQuestion.last()

        assertEquals(actualQuestion.id, expectedQuestion.id)
    }

    @Test
    fun `test current question equals the last question when the last question is answered`() = runTest {
        coEvery { examRepo.getQuestionsBySubject(testSubject) } returns testListOfQuestion

        viewmodel.updateMode(ExamSubMode.ALL_QUESTIONS.name)
        viewmodel.updateSubject(testSubject.title)
        advanceUntilIdle()

        testListOfQuestion.forEach {
            viewmodel.proceedToTheNextQuestion()
            advanceUntilIdle()
        }

        val actualQuestion = viewmodel.currentQuestion.value
        val expectedQuestion = testListOfQuestion.last()

        assertEquals(actualQuestion.id, expectedQuestion.id)
    }

    @Test
    fun `test selected option is correct`() = runTest {
        coEvery { examRepo.getQuestionsBySubject(testSubject) } returns testListOfQuestion

        viewmodel.updateMode(ExamSubMode.ALL_QUESTIONS.name)
        viewmodel.updateSubject(testSubject.title)

        advanceUntilIdle()
        viewmodel.currentQuestion.value.options.first().selected = true

        assertTrue(viewmodel.isSelectedOptionCorrect())
        assertFalse(viewmodel.currentQuestion.value.options.last().selected)
    }

    @Test
    fun `test selected option is incorrect`() = runTest {
        coEvery { examRepo.getQuestionsBySubject(testSubject) } returns testListOfQuestion

        viewmodel.updateMode(ExamSubMode.ALL_QUESTIONS.name)
        viewmodel.updateSubject(testSubject.title)

        advanceUntilIdle()
        viewmodel.currentQuestion.value.options.last().selected = true

        assertFalse(viewmodel.isSelectedOptionCorrect())
        assertFalse(viewmodel.currentQuestion.value.options.first().selected)
    }

    @Test
    fun `proceed to the next question updates current question`() = runTest {
        coEvery { examRepo.getQuestionsBySubject(testSubject) } returns testListOfQuestion

        viewmodel.updateMode(ExamSubMode.ALL_QUESTIONS.name)
        viewmodel.updateSubject(testSubject.title)
        advanceUntilIdle()

        viewmodel.proceedToTheNextQuestion()
        advanceUntilIdle()

        assertEquals("2", viewmodel.currentQuestion.value.id)
    }

    @Test
    fun `save answer persists the answer`() = runTest {
        coEvery { examRepo.getQuestionsBySubject(testSubject) } returns testListOfQuestion
        coEvery { examRepo.upsertExamResult(any()) } returns "examId"
        coEvery { examRepo.upsertAnswer(any()) } returns ResultState.Success(Unit)

        viewmodel.updateMode(ExamSubMode.ALL_QUESTIONS.name)
        viewmodel.updateSubject(testSubject.title)
        advanceUntilIdle()

        viewmodel.saveAnswer()
        advanceUntilIdle()

        coVerify { examRepo.upsertAnswer(any()) }
    }

    @Test
    fun `is last question returns true for the last question`() = runTest {
        coEvery { examRepo.getQuestionsBySubject(testSubject) } returns testListOfQuestion

        viewmodel.updateMode(ExamSubMode.ALL_QUESTIONS.name)
        viewmodel.updateSubject(testSubject.title)
        advanceUntilIdle()

        viewmodel.proceedToTheNextQuestion()
        advanceUntilIdle()

        assertTrue(viewmodel.isLastQuestion())
    }

    @Test
    fun `is last question returns false for non-last question`() = runTest {
        coEvery { examRepo.getQuestionsBySubject(testSubject) } returns testListOfQuestion

        viewmodel.updateMode(ExamSubMode.ALL_QUESTIONS.name)
        viewmodel.updateSubject(testSubject.title)

        advanceUntilIdle()

        assertFalse(viewmodel.isLastQuestion())
    }

    @Test
    fun `save answer persists all answers`() = runTest {
        coEvery { examRepo.getQuestionsBySubject(testSubject) } returns testListOfQuestion
        coEvery { examRepo.upsertExamResult(any()) } returns "examId"
        coEvery { examRepo.upsertAnswer(any()) } returns ResultState.Success(Unit)

        viewmodel.updateMode(ExamSubMode.ALL_QUESTIONS.name)
        viewmodel.updateSubject(testSubject.title)
        advanceUntilIdle()

        testListOfQuestion.forEach {
            viewmodel.saveAnswer()
            advanceUntilIdle()
        }

        coVerify(exactly = testListOfQuestion.size) { examRepo.upsertAnswer(any()) }
    }

    @Test
    fun `test unanswered question returned`() = runTest {
        coEvery { examRepo.getQuestionsBySubject(testSubject) } returns testListOfQuestion
        coEvery {
            examRepo.getUnansweredAndIncorrectQuestionsBySubject(
                testSubject,
                any(String::class)
            )
        } returns listOf(testListOfQuestion.first())

        viewmodel.updateMode(ExamSubMode.WORK_ON_MISTAKES.name)
        viewmodel.updateSubject(testSubject.title)
        advanceUntilIdle()

        coVerify() { examRepo.getUnansweredAndIncorrectQuestionsBySubject(testSubject, any()) }
    }


    @Test
    fun `test category is set`() = runTest {
        coEvery { examRepo.getQuestionsBySubject(testSubject) } returns testListOfQuestion

        viewmodel.updateMode(ExamSubMode.ALL_QUESTIONS.name)
        viewmodel.updateSubject(testSubject.title)
        advanceUntilIdle()

        viewmodel.saveAnswer()
        advanceUntilIdle()

        assertNotEquals(viewmodel.selectedCategory, ExamCategory.UNDEFINED)
    }
}