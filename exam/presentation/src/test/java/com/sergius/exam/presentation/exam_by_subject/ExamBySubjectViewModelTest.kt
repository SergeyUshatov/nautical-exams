package com.sergius.exam.presentation.exam_by_subject

import app.cash.turbine.test
import com.sergius.admob.data.IInterstitialAdManager
import com.sergius.common.test.MainCoroutineExtension
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.exam.fakes.AdMobManagerFake
import com.sergius.exam.fakes.AppSettingsFake
import com.sergius.exam.fakes.ExamRepositoryFake
import com.sergius.exam.fakes.getTestQuestions
import com.sergius.exam.fakes.getTestQuestionsNumbers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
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

    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
    private val coroutineScope = CloseableCoroutineScope(SupervisorJob() + testDispatcher)

    private val examRepo: ExamRepository = ExamRepositoryFake()
    private val appSettings: AppSettings = AppSettingsFake()
    private val admobManager: IInterstitialAdManager = AdMobManagerFake()

    private lateinit var viewmodel: ExamBySubjectViewModel

    private val testCategory = ExamCategory.PER
    private val testSubject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE

    @BeforeEach
    fun setup() {
        runBlocking {
            appSettings.saveCurrentUserId("1")
            appSettings.saveSelectedCategory(testCategory)
            appSettings.setSelectedSubject(testSubject)
        }

        viewmodel = ExamBySubjectViewModel(examRepo, appSettings, admobManager, testDispatcher, coroutineScope)
    }

    @Test
    fun `test question numbers list is set`() = runTest(testDispatcher) {
        loadQuestions()
        val expectedNumbers = examRepo.getTestQuestionsNumbers()
        val actual = viewmodel.state.value.questionsNumbers.map { it.questionNumber }

        assertEquals(expectedNumbers, actual)
    }

    @Test
    fun `test current question is set`() = runTest(testDispatcher) {
        loadQuestions()
        val actualQuestion = viewmodel.state.value.currentQuestion
        val expectedQuestion = examRepo.getTestQuestions().first()

        assertEquals(expectedQuestion.id, actualQuestion.id)
    }

    @Test
    fun `test current question is set to next question`() = runTest(testDispatcher) {
        loadQuestions()
        viewmodel.proceedToTheNextQuestion()
        advanceUntilIdle()

        val actualQuestion = viewmodel.state.value.currentQuestion
        val expectedQuestion = examRepo.getTestQuestions().last()

        assertEquals(expectedQuestion.id, actualQuestion.id)
    }

    @Test
    fun `test current question equals the last question when the last question is answered`() = runTest(testDispatcher) {
        loadQuestions()
        viewmodel.state.value.questionsNumbers.forEach { _ ->
            viewmodel.proceedToTheNextQuestion()
            advanceUntilIdle()
        }

        val actualQuestion = viewmodel.state.value.currentQuestion
        val expectedQuestion = examRepo.getTestQuestions().last()

        assertEquals(expectedQuestion.id, actualQuestion.id)
    }

    @Test
    fun `test selected option is correct`() = runTest(testDispatcher) {
        loadQuestions()
        advanceUntilIdle()
        viewmodel.state.value.currentQuestion.options.first().selected = true

        assertTrue(viewmodel.isSelectedOptionCorrect())
        assertFalse(viewmodel.state.value.currentQuestion.options.last().selected)
    }

    @Test
    fun `test selected option is incorrect`() = runTest(testDispatcher) {
        loadQuestions()
        viewmodel.state.value.currentQuestion.options.last().selected = true

        assertFalse(viewmodel.isSelectedOptionCorrect())
        assertFalse(viewmodel.state.value.currentQuestion.options.first().selected)
    }

    @Test
    fun `proceed to the next question updates current question`() = runTest(testDispatcher) {
        loadQuestions()
        viewmodel.proceedToTheNextQuestion()
        advanceUntilIdle()

        assertEquals("2", viewmodel.state.value.currentQuestion.id)
    }

    @Test
    fun `is last question returns true for the last question`() = runTest(testDispatcher) {
        loadQuestions()
        viewmodel.proceedToTheNextQuestion()
        advanceUntilIdle()

        assertTrue(viewmodel.state.value.isLastQuestion())
    }

    @Test
    fun `is last question returns false for non-last question`() = runTest(testDispatcher) {
        loadQuestions()
        assertFalse(viewmodel.state.value.isLastQuestion())
    }

    @Test
    fun `test unanswered question returned`() = runTest(testDispatcher) {
        loadQuestions()
        val questions = examRepo.getUnansweredAndIncorrectQuestionsBySubject(testSubject, appSettings.getCurrentUserId())
        val expectedQuestions = examRepo.getTestQuestions()

        assertEquals(expectedQuestions, questions)
    }


    @Test
    fun `test category is set`() = runTest(testDispatcher) {
        loadQuestions()
        assertNotEquals(ExamCategory.UNDEFINED, viewmodel.state.value.selectedCategory)
    }

    private suspend fun loadQuestions() {
        viewmodel.state.test {
            val state1 = awaitItem()
            assertTrue(state1.isLoading)

            val state2 = awaitItem()
            assertFalse(state2.isLoading)
        }
    }
}