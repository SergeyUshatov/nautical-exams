package com.sergius.nautical.exams.simulate_exam_overview

import com.google.common.truth.Truth
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamStatus
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.nautical.exams.UiTestBase
import com.sergius.nautical.exams.ext.numbers
import com.sergius.nautical.exams.ext.optionsOf
import com.sergius.nautical.exams.ext.randomIncorrectOption
import com.sergius.nautical.exams.ext.waiUntilQuestionsSynced
import com.sergius.nautical.exams.robots.ExamResultRobot
import com.sergius.nautical.exams.robots.ExamScreenRobot
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test

class SimulateExamOverviewUiTest : UiTestBase() {
    private lateinit var category: ExamCategory
    private lateinit var userId: String
    private val testSubject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE

    @Before
    fun setUp() {
        runBlocking {
            category = appSettings.getSelectedCategory()
            userId = appSettings.getCurrentUserId()

            waiUntilQuestionsSynced(
                dataSource = localDataSource
            )
            examRepo.resetProgress()

            simulateExamOverviewScreenRobot = examBySubjectScreenRobot
                .clickOnSimulateExam()
            examResultRobot = ExamResultRobot(composeRule)
        }
    }

    @Test
    fun testSimulateExamLayoutWithoutExamHistory() = runBlocking<Unit> {
        simulateExamOverviewScreenRobot
            .assertSelectedCategoryDisplayed(category)
            .assertStartExamButtonIsDisplayed()
            .assertNoHistoryResultsDisplayed()
    }

    @Test
    fun testSimulateExamStarted() = runBlocking<Unit> {
        val questions = examRepo.getExamQuestionsByCategory(category)
        val questionTexts = questions.map { it.question }

        val examScreenRobot = startExam()

        examScreenRobot
            .assertStopExamIsDisplayed()
            .assertStopExamPosition()
            .assertStopExamSize()
            .assertCategoryIsDisplayed(category)
            .assertQuestionNumbersContainerIsDisplayed()
            .assertQuestionTextIsDisplayed()
            .assertQuestionOptionsAreDisplayed(optionsAmount)

        val actualQuestionText = examScreenRobot.fetchQuestionText()
        val actualOptions = examScreenRobot.fetchDisplayedOptions()
        val expectedNumbers = questions.numbers()
        val actualNumbers = examScreenRobot.fetchQuestionNumbers()
        val expectedOptions = questions.optionsOf(actualQuestionText, actualOptions)

        Truth.assertThat(actualNumbers).hasSize(questions.size)
        Truth.assertThat(actualNumbers).containsExactlyElementsIn(expectedNumbers).inOrder()
        Truth.assertThat(actualQuestionText).isIn(questionTexts)
        Truth.assertThat(actualOptions).hasSize(optionsAmount)
        Truth.assertThat(actualOptions).containsExactlyElementsIn(expectedOptions)
    }

    @Test
    fun testFinishExamWhenAllAnsweredIncorrectly() = runBlocking<Unit> {
        val questions = examRepo.getExamQuestionsByCategory(category)
        val examScreenRobot = startExam()

        questions.forEachIndexed { index, _ ->
            val currentQuestion = examScreenRobot.fetchQuestionText()
            val displayedOptions = examScreenRobot.fetchDisplayedOptions()

            val option = questions.randomIncorrectOption(currentQuestion, displayedOptions)
            examScreenRobot.selectOption(option)

            if (index < questions.size - 1) {
                examScreenRobot
                    .clickOnNextQuestion()
                    .waitUntilNextQuestionIsDisplayed(currentQuestion)
            } else {
                examScreenRobot
                    .assertFinishExamButtonIsDisplayed()
            }
        }

        clickOnFinishAndAssert(examScreenRobot)

        examResultRobot
            .assertGoBackButtonIsDisplayed()
            .assertExamCategoryIsDisplayed(category)
            .assertResultBoxIsDisplayed()
            .assertExamStatusIsDisplayed()
            .assertExamStatusIs(ExamStatus.Failed)
            .assertCorrectAnswersIsDisplayed()
            .assertCorrectAnswersCount(correctAnswers = 0, totalAnswers = questions.size)
            .assertIncorrectAnswersIsDisplayed()
            .assertIncorrectAnswersCount(incorrectAnswers = questions.size, totalAnswers = questions.size)
            .assertHideAnswersButtonIsDisplayed()
            .assertAnswersAreDisplayed()

        questions.forEach {
            examResultRobot
                .scrollToAnswer(it.question)
        }
    }

    @Test
    fun testExamResultShowHideAnswers() = runBlocking<Unit> {
        val questions = examRepo.getExamQuestionsByCategory(category)
        val examScreenRobot = startExam()

        questions.forEachIndexed { index, _ ->
            val currentQuestion = examScreenRobot.fetchQuestionText()
            val displayedOptions = examScreenRobot.fetchDisplayedOptions()
            val option = questions.randomIncorrectOption(currentQuestion, displayedOptions)
            examScreenRobot.selectOption(option)

            if (index < questions.size - 1) {
                examScreenRobot
                    .clickOnNextQuestion()
                    .waitUntilNextQuestionIsDisplayed(currentQuestion)
            } else {
                examScreenRobot
                    .assertFinishExamButtonIsDisplayed()
            }
        }

        clickOnFinishAndAssert(examScreenRobot)

        examResultRobot
            .assertHideAnswersButtonIsDisplayed()
            .assertAnswersAreDisplayed()
            .clickOnHideAnswers()
            .assertAnswersAreNotDisplayed()
            .clickOnShowAnswers()
            .assertAnswersAreDisplayed()
    }

    @Test
    fun testExamResultBackToSimulation() = runBlocking<Unit> {
        val questions = examRepo.getExamQuestionsByCategory(category)
        val examScreenRobot = startExam()

        questions.forEachIndexed { index, _ ->
            val currentQuestion = examScreenRobot.fetchQuestionText()
            val displayedOptions = examScreenRobot.fetchDisplayedOptions()
            val option = questions.randomIncorrectOption(currentQuestion, displayedOptions)
            examScreenRobot.selectOption(option)

            if (index < questions.size - 1) {
                examScreenRobot
                    .clickOnNextQuestion()
                    .waitUntilNextQuestionIsDisplayed(currentQuestion)
            } else {
                examScreenRobot
                    .assertFinishExamButtonIsDisplayed()
            }
        }

        clickOnFinishAndAssert(examScreenRobot)

        examResultRobot
            .clickOnGoBack()
            .assertHistoryItemsAreDisplayed(expectedCount = 1)
            .assertExamHistoryItemStatus(ExamStatus.Failed)
            .assertExamHistoryItemCorrectAnswers(0, questions.size)
            .assertExamHistoryItemDateIsDisplayed()
            .clickOnHistoryItem(0)
            .assertGoBackButtonIsDisplayed()
            .assertExamCategoryIsDisplayed(category)
            .assertResultBoxIsDisplayed()
            .assertExamStatusIsDisplayed()
            .assertExamStatusIs(ExamStatus.Failed)
            .assertCorrectAnswersIsDisplayed()
            .assertCorrectAnswersCount(correctAnswers = 0, totalAnswers = questions.size)
            .assertIncorrectAnswersIsDisplayed()
            .assertIncorrectAnswersCount(incorrectAnswers = questions.size, totalAnswers = questions.size)
            .assertHideAnswersButtonIsDisplayed()
            .assertAnswersAreDisplayed()
    }

    private fun clickOnFinishAndAssert(examScreenRobot: ExamScreenRobot) {
        examScreenRobot.clickOnFinishExam()
    }

    private fun startExam(): ExamScreenRobot = simulateExamOverviewScreenRobot.clickOnStartExamButton()
}