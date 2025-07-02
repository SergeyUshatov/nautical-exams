package com.sergius.exam.presentation.exam_by_subject

import app.cash.turbine.test
import com.sergius.admob.data.IInterstitialAdManager
import com.sergius.common.test.MainCoroutineExtension
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamSubMode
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

    private var examRepo: ExamRepository = ExamRepositoryFake()
    private var appSettings: AppSettings = AppSettingsFake()
    private var admobManager: IInterstitialAdManager = AdMobManagerFake()

    private lateinit var viewmodel: ExamBySubjectViewModel

    private val testSubject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE

    @BeforeEach
    fun setup() {
        runBlocking {
            appSettings.saveCurrentUserId("1")
            appSettings.saveSelectedCategory(ExamCategory.PER)
        }

        viewmodel = ExamBySubjectViewModel(examRepo, appSettings, admobManager, testDispatcher, coroutineScope)
    }

    @Test
    fun `test question numbers list is set`() = runTest(testDispatcher) {
        loadQuestions()
        val expectedNumbers = examRepo.getTestQuestionsNumbers()
        val actual = viewmodel.questionsNumbers.map { it.questionNumber }

        assertEquals(expectedNumbers, actual)
    }

    @Test
    fun `test current question is set`() = runTest(testDispatcher) {
        loadQuestions()
        val actualQuestion = viewmodel.currentQuestion.value
        val expectedQuestion = examRepo.getTestQuestions().first()

        assertEquals(expectedQuestion.id, actualQuestion.id)
    }

    @Test
    fun `test current question is set to next question`() = runTest(testDispatcher) {
        loadQuestions()
        viewmodel.proceedToTheNextQuestion()
        advanceUntilIdle()

        val actualQuestion = viewmodel.currentQuestion.value
        val expectedQuestion = examRepo.getTestQuestions().last()

        assertEquals(expectedQuestion.id, actualQuestion.id)
    }

    @Test
    fun `test current question equals the last question when the last question is answered`() = runTest(testDispatcher) {
        loadQuestions()
        viewmodel.questionsNumbers.forEach {
            viewmodel.proceedToTheNextQuestion()
            advanceUntilIdle()
        }

        val actualQuestion = viewmodel.currentQuestion.value
        val expectedQuestion = examRepo.getTestQuestions().last()

        assertEquals(expectedQuestion.id, actualQuestion.id)
    }

    @Test
    fun `test selected option is correct`() = runTest(testDispatcher) {
        loadQuestions()
        advanceUntilIdle()
        viewmodel.currentQuestion.value.options.first().selected = true

        assertTrue(viewmodel.isSelectedOptionCorrect())
        assertFalse(viewmodel.currentQuestion.value.options.last().selected)
    }

    @Test
    fun `test selected option is incorrect`() = runTest(testDispatcher) {
        loadQuestions()
        viewmodel.currentQuestion.value.options.last().selected = true

        assertFalse(viewmodel.isSelectedOptionCorrect())
        assertFalse(viewmodel.currentQuestion.value.options.first().selected)
    }

    @Test
    fun `proceed to the next question updates current question`() = runTest(testDispatcher) {
        loadQuestions()
        viewmodel.proceedToTheNextQuestion()
        advanceUntilIdle()

        assertEquals("2", viewmodel.currentQuestion.value.id)
    }

    @Test
    fun `is last question returns true for the last question`() = runTest(testDispatcher) {
        loadQuestions()
        viewmodel.proceedToTheNextQuestion()
        advanceUntilIdle()

        assertTrue(viewmodel.isLastQuestion())
    }

    @Test
    fun `is last question returns false for non-last question`() = runTest(testDispatcher) {
        loadQuestions()
        assertFalse(viewmodel.isLastQuestion())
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
        assertNotEquals(ExamCategory.UNDEFINED, viewmodel.selectedCategory)
    }

    private suspend fun loadQuestions() {
        viewmodel.isLoading.test {
            val emission1 = awaitItem()
            assertFalse(emission1)

            viewmodel.start(mode = ExamSubMode.ALL_QUESTIONS.name, subject = testSubject.title)
            val emission2 = awaitItem()
            assertTrue(emission2)

            val emission3 = awaitItem()
            assertFalse(emission3)
        }
    }
}