package com.sergius.nautical.exams.exam_by_subject

import com.google.common.truth.Truth
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.nautical.exams.UiTestBase
import com.sergius.nautical.exams.ext.correctOption
import com.sergius.nautical.exams.ext.numbers
import com.sergius.nautical.exams.ext.optionsOf
import com.sergius.nautical.exams.ext.randomIncorrectOption
import com.sergius.nautical.exams.ext.waiUntilQuestionsSynced
import com.sergius.nautical.exams.robots.ExamScreenRobot
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test

class ExamBySubjectUiTest : UiTestBase() {
    private var testSubject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE

    @Before
    fun setup() {
        runBlocking {
            settingsScreenRobot = examBySubjectScreenRobot
                .clickOnSettings()

            waiUntilQuestionsSynced(
                dataSource = localDataSource
            )

            examRepo.resetProgress()
        }
    }

    @Test
    fun testExamBySubjectLayout() = runBlocking<Unit> {
        val questions = examRepo.getQuestionsBySubject(testSubject)
        val questionTexts = questions.map { it.question }

        //arrange
        val examScreenRobot = startExam(subject = testSubject)
            .assertStopExamIsDisplayed()
//            .assertStopExamPosition()
//            .assertStopExamSize()
            .assertSubjectIsDisplayed(subject = testSubject)
            .assertQuestionNumbersContainerIsDisplayed()
            .assertQuestionTextIsDisplayed()
            .assertQuestionOptionsAreDisplayed(optionsAmount)

        val actualQuestionText = examScreenRobot.fetchQuestionText()
        val actualOptions = examScreenRobot.fetchDisplayedOptions()
        val expectedNumbers = questions.numbers()
        val actualNumbers = examScreenRobot.fetchQuestionNumbers()
        val expectedOptions = questions.optionsOf(actualQuestionText, actualOptions)

        Truth.assertThat(actualNumbers.size).isLessThan(questions.size)
//        Truth.assertThat(actualNumbers).isIn(expectedNumbers)
        Truth.assertThat(actualQuestionText).isIn(questionTexts)
        Truth.assertThat(actualOptions).hasSize(optionsAmount)
        Truth.assertThat(actualOptions).containsExactlyElementsIn(expectedOptions)
    }

    @Test
    fun testNextQuestionButtonDisplayedWhenIncorrectOptionSelected() = runBlocking<Unit> {
        val questions = examRepo.getQuestionsBySubject(testSubject)
        val examScreenRobot = startExam(testSubject)
        val actualQuestionText = examScreenRobot.fetchQuestionText()
        val actualOptions = examScreenRobot.fetchDisplayedOptions()
        val incorrectOption = questions.randomIncorrectOption(actualQuestionText, actualOptions)

        examScreenRobot
            .selectOption(incorrectOption)
            .assertNextQuestionButtonIsDisplayed()
    }

    @Test
    fun testNextQuestionLoadedWhenCorrectOptionSelected() = runBlocking<Unit> {
        val questions = examRepo.getQuestionsBySubject(testSubject)

        //arrange
        val examScreenRobot = startExam(testSubject)
        val currentQuestion = examScreenRobot.fetchQuestionText()
        val displayedOptions = examScreenRobot.fetchDisplayedOptions()
        val correctOption = questions.correctOption(currentQuestion, displayedOptions)

        examScreenRobot
            .selectOption(correctOption)
            .assertNextQuestionButtonIsNotDisplayed()
            .waitUntilNextQuestionIsDisplayed(currentQuestion)

        val currentQuestion2 = examScreenRobot.fetchQuestionText()
        val displayedOptions2 = examScreenRobot.fetchDisplayedOptions()
        val expectedOptions = questions.optionsOf(currentQuestion2, displayedOptions2)

        val actualOptions = examScreenRobot.fetchDisplayedOptions()
        Truth.assertThat(currentQuestion2).isNotEqualTo(currentQuestion)
        Truth.assertThat(actualOptions).containsExactlyElementsIn(expectedOptions)
    }

    @Test
    fun testFinishExamWhenAllAnsweredIncorrectly() = runBlocking {
        val subject = ExamSubject.PNB_PER_MOORING_AND_ANCHORING_ELEMENTS
        val questions = examRepo.getQuestionsBySubject(subject)

        val examScreenRobot = startExam(subject)

        questions.forEachIndexed { index, _ ->
            val currentQuestion = examScreenRobot.fetchQuestionText()
            val displayedOptions = examScreenRobot.fetchDisplayedOptions()
            val option = questions.randomIncorrectOption(currentQuestion, displayedOptions)

            examScreenRobot.selectOption(option)

            if (index < questions.size - 1) {
                examScreenRobot
                    .clickOnNextQuestion()
//                    .waitUntilNextQuestionIsDisplayed(currentQuestion)
            } else {
                examScreenRobot
                    .assertFinishExamButtonIsDisplayed()
            }
        }

        clickOnFinishAndAssert(examScreenRobot)
    }

    @Test
    fun testFinishExamWhenAllAnsweredCorrectly() = runBlocking {
        testSubject = ExamSubject.PNB_PER_MOORING_AND_ANCHORING_ELEMENTS
        val questions = examRepo.getQuestionsBySubject(testSubject)
        val examScreenRobot = startExam(testSubject)

        questions.forEachIndexed { index, _ ->
            val currentQuestion = examScreenRobot.fetchQuestionText()
            val displayedOptions = examScreenRobot.fetchDisplayedOptions()
            val option = questions.correctOption(currentQuestion, displayedOptions)
            examScreenRobot.selectOption(option)

            if (index < questions.size - 1) {
                examScreenRobot
                    .waitUntilNextQuestionIsDisplayed(currentQuestion)
            } else {
                examScreenRobot
                    .assertFinishExamButtonIsDisplayed()
            }
        }

        clickOnFinishAndAssert(examScreenRobot)
    }

    private fun startExam(subject: ExamSubject): ExamScreenRobot {
        return settingsScreenRobot
            .clickOnExamBySubject()
            .assertSubjectDisplayed(subject)
            .clickOnSubject(subject = subject)
    }

    private fun clickOnFinishAndAssert(examScreenRobot: ExamScreenRobot) {
        examScreenRobot
            .clickOnFinishExam()
            .assertAllQuestionsModeButtonIsDisplayed()
    }
}