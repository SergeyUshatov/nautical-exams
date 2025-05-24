package com.sergius.nautical_exams.exam_by_subject

import com.google.common.truth.Truth
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.nautical_exams.UiTestBase
import com.sergius.nautical_exams.ext.correctOption
import com.sergius.nautical_exams.ext.numbers
import com.sergius.nautical_exams.ext.optionsOf
import com.sergius.nautical_exams.ext.randomIncorrectOption
import com.sergius.nautical_exams.ext.waiUntilQuestionsSynced
import com.sergius.nautical_exams.robots.ExamScreenRobot
import kotlinx.coroutines.delay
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
                dataSource = localDataSource,
                subject = testSubject
            )

            examRepo.resetProgress()
        }
    }

    @Test
    fun testExamBySubjectLayout() = runBlocking<Unit> {
        val questions = examRepo.getExamQuestionsBySubject(testSubject)
        val questionTexts = questions.map { it.question }

        //arrange
        val examScreenRobot = settingsScreenRobot
            .clickOnExamBySubject()
            .clickOnSubject(subject = testSubject)
            .assertStopExamIsDisplayed()
            .assertStopExamPosition()
            .assertStopExamSize()
            .assertSubjectIsDisplayed(subject = testSubject)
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
    fun testNextQuestionButtonDisplayedWhenIncorrectOptionSelected() = runBlocking<Unit> {
        val questions = examRepo.getExamQuestionsBySubject(ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE)

        //arrange
        delay(5000)
        val examScreenRobot = startExam(testSubject)
        val actualQuestionText = examScreenRobot.fetchQuestionText()
        val incorrectOption = questions.randomIncorrectOption(actualQuestionText)

        examScreenRobot
            .selectOption(incorrectOption)
            .assertNextQuestionButtonIsDisplayed()
    }

    @Test
    fun testNextQuestionLoadedWhenCorrectOptionSelected() = runBlocking<Unit> {
        val questions = examRepo.getExamQuestionsBySubject(testSubject)

        //arrange
        delay(5000)
        val examScreenRobot = startExam(testSubject)
        val currentQuestion = examScreenRobot.fetchQuestionText()
        val correctOption = questions.correctOption(currentQuestion)

        examScreenRobot
            .selectOption(correctOption)
            .assertNextQuestionButtonIsNotDisplayed()
            .waitUntilNextQuestionIsDisplayed(currentQuestion)

        val currentQuestion2 = examScreenRobot.fetchQuestionText()
        val expectedOptions = questions.optionsOf(currentQuestion2)

        val actualOptions = examScreenRobot.fetchDisplayedOptions()
        Truth.assertThat(currentQuestion2).isNotEqualTo(currentQuestion)
        Truth.assertThat(actualOptions).containsExactlyElementsIn(expectedOptions)
    }

    @Test
    fun testFinishExamWhenAllAnsweredIncorrectly() = runBlocking<Unit> {
        val subject = ExamSubject.PNB_PER_MOORING_AND_ANCHORING_ELEMENTS
        val questions = examRepo.getExamQuestionsBySubject(subject)

        delay(5000)
        val examScreenRobot = startExam(subject)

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
    }

    @Test()
    fun testFinishExamWhenAllAnsweredCorrectly() = runBlocking<Unit> {
        testSubject = ExamSubject.PNB_PER_MOORING_AND_ANCHORING_ELEMENTS
        val questions = examRepo.getExamQuestionsBySubject(testSubject)

        delay(5000)
        val examScreenRobot = startExam(testSubject)

        questions.forEachIndexed { index, _ ->
            var currentQuestion = examScreenRobot.fetchQuestionText()
            val option = questions.correctOption(currentQuestion)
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
            .clickOnSubject(subject)
    }

    private fun clickOnFinishAndAssert(examScreenRobot: ExamScreenRobot) {
        examScreenRobot
            .clickOnFinishExam()
            .assertAllQuestionsModeButtonIsDisplayed()
    }
}