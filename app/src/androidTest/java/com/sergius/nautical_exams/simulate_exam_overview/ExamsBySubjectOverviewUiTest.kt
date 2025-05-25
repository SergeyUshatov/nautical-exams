package com.sergius.nautical_exams.simulate_exam_overview

import com.google.common.truth.Truth
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.nautical_exams.UiTestBase
import com.sergius.nautical_exams.ext.numbers
import com.sergius.nautical_exams.ext.optionsOf
import com.sergius.nautical_exams.ext.randomIncorrectOption
import com.sergius.nautical_exams.ext.waiUntilQuestionsSynced
import com.sergius.nautical_exams.robots.ExamResultRobot
import com.sergius.nautical_exams.robots.ExamScreenRobot
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test

class ExamsBySubjectOverviewUiTest: UiTestBase() {
    private lateinit var category: ExamCategory
    private lateinit var userId: String
    private val testSubject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE

    @Before
    fun setUp() {
        runBlocking {
            category = appSettings.getSelectedCategory()
            userId = appSettings.getCurrentUserId()

            waiUntilQuestionsSynced(
                dataSource = localDataSource,
                subject = testSubject
            )
            examRepo.resetProgress()

            simulateExamOverviewScreenRobot = examBySubjectScreenRobot
                .clickOnSimulateExam()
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
        val expectedOptions = questions.optionsOf(actualQuestionText)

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
            var currentQuestion = examScreenRobot.fetchQuestionText()
            val option = questions.randomIncorrectOption(currentQuestion)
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

        ExamResultRobot(composeRule)
            .assertExamCategoryIsDisplayed(category)
            .assertResultBoxIsDisplayed()

    }

    private fun clickOnFinishAndAssert(examScreenRobot: ExamScreenRobot) {
        examScreenRobot.clickOnFinishExam()
    }

    private fun startExam(): ExamScreenRobot = simulateExamOverviewScreenRobot.clickOnStartExamButton()
}