package com.sergius.exam.presentation.exam_by_subject

import app.cash.turbine.test
import com.sergius.admob.data.IInterstitialAdManager
import com.sergius.common.test.MainCoroutineExtension
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.exam.AnswerOption
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.Question
import com.sergius.core.domain.exam.QuestionOption
import com.sergius.core.domain.util.ResultState
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(MainCoroutineExtension::class)
class ExamBySubjectViewModelOnMockTest {

    private lateinit var appSettings: AppSettings
    private lateinit var admobManager: IInterstitialAdManager
    private lateinit var examRepo: ExamRepository
    private lateinit var viewmodel: ExamBySubjectViewModel

    private val testSubject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE
    private val testListOfQuestion: List<Question> = listOf(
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
        appSettings = mockk()
        admobManager = mockk()
        examRepo = mockk(relaxed = true)

        coEvery { appSettings.getCurrentUserId() } returns "1"
        coEvery { appSettings.getSelectedCategory() } returns ExamCategory.PER

        viewmodel = ExamBySubjectViewModel(examRepo, appSettings, admobManager)
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `save answer persists the answer`() = runTest {
        coEvery { examRepo.getQuestionsBySubject(testSubject) } returns testListOfQuestion
        coEvery { examRepo.upsertExamResult(any()) } returns "examId"
        coEvery { examRepo.upsertAnswer(any()) } returns ResultState.Success("123")

        viewmodel.isLoading.test {
            val emission1 = awaitItem()
            assertFalse(emission1)

            viewmodel.start(mode = ExamSubMode.ALL_QUESTIONS.name, subject = testSubject.title)
            val emission2 = awaitItem()
            assertTrue(emission2)

            val emission3 = awaitItem()
            assertFalse(emission3)
        }

        viewmodel.saveAnswer()
        advanceUntilIdle()

        coVerify { examRepo.upsertAnswer(any()) }
    }

    @Test
    fun `save answer persists all answers`() = runTest {
        coEvery { examRepo.getQuestionsBySubject(testSubject) } returns testListOfQuestion
        coEvery { examRepo.upsertExamResult(any()) } returns "examId"
        coEvery { examRepo.upsertAnswer(any()) } returns ResultState.Success("id123")

        viewmodel.isLoading.test {
            val emission1 = awaitItem()
            assertFalse(emission1)

            viewmodel.start(mode = ExamSubMode.ALL_QUESTIONS.name, subject = testSubject.title)
            val emission2 = awaitItem()
            assertTrue(emission2)

            val emission3 = awaitItem()
            assertFalse(emission3)

            val emission4 = awaitItem()
            assertTrue(emission4)
        }

        testListOfQuestion.forEach {
            viewmodel.saveAnswer()
            advanceUntilIdle()
        }

        coVerify(exactly = testListOfQuestion.size) { examRepo.upsertAnswer(any()) }
    }

}