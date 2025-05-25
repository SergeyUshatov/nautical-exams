package com.sergius.nautical_exams.robots

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onChild
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamSubject

import com.sergius.nautical_exams.ExamComposeRule
import com.sergius.nautical_exams.ext.ResourceUtil.getStringResource
import com.sergius.nautical_exams.ext.getTexts
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking


@OptIn(ExperimentalTestApi::class)
class ExamScreenRobot(
    private val composeRule: ExamComposeRule
) {
    private val stopExamLabel = getStringResource(com.sergius.core.presentation.designsystem.R.string.stop_test)
    private val questionTextLabel = getStringResource(com.sergius.core.presentation.designsystem.R.string.question_text)
    private val questionNumbersLabel = getStringResource(com.sergius.exam.presentation.R.string.question_numbers)
    private val questionNumberLabel = getStringResource(com.sergius.exam.presentation.R.string.question_number)
    private val answerOptionLabel = getStringResource(com.sergius.exam.presentation.R.string.answer_option)
    private val nextQuestionLabel = getStringResource(com.sergius.exam.presentation.R.string.next_question)
    private val finishExamLabel = getStringResource(com.sergius.exam.presentation.R.string.finish_exam)

    fun assertStopExamIsDisplayed(): ExamScreenRobot {
        composeRule.onNodeWithContentDescription(stopExamLabel)
            .assertIsDisplayed()
        return this
    }

    fun assertStopExamPosition(): ExamScreenRobot {
        composeRule.onNodeWithContentDescription(stopExamLabel)
            .assertLeftPositionInRootIsEqualTo(0.dp)
            .assertTopPositionInRootIsEqualTo(56.dp)
        return this
    }

    fun assertStopExamSize(): ExamScreenRobot {
        composeRule.onNodeWithContentDescription(stopExamLabel)
            .assertHeightIsEqualTo(40.dp)
            .assertWidthIsEqualTo(72.dp)
        return this
    }

    fun assertSubjectIsDisplayed(subject: ExamSubject): ExamScreenRobot {
        composeRule.onNodeWithText(subject.title).assertIsDisplayed()
        return this
    }

    fun assertQuestionNumbersContainerIsDisplayed(): ExamScreenRobot {
        composeRule.onNodeWithContentDescription(questionNumbersLabel)
            .isDisplayed()
        return this
    }

    fun fetchQuestionNumbers(): List<String> {
        composeRule.waitForIdle()
        return with(composeRule.onAllNodesWithContentDescription(questionNumberLabel)) {
            fetchSemanticsNodes().mapIndexed { index, _ ->
                get(index).onChild().getTexts()
            }.flatten()
        }
    }

    fun assertQuestionTextIsDisplayed(): ExamScreenRobot {
        composeRule.onNodeWithContentDescription(questionTextLabel)
            .assertIsDisplayed()
        return this
    }

    fun assertQuestionOptionsAreDisplayed(optionsAmount: Int): ExamScreenRobot {
        composeRule.onAllNodesWithContentDescription(answerOptionLabel)
            .assertCountEquals(optionsAmount)
        return this
    }

    fun fetchQuestionText(): String {
        return composeRule.onNodeWithContentDescription(questionTextLabel)
            .getTexts().first()
    }

    fun fetchDisplayedOptions(): List<String> {
        return composeRule.onAllNodesWithContentDescription(answerOptionLabel)
            .getTexts()
    }

    fun selectOption(option: String): ExamScreenRobot {
        composeRule.onNodeWithText(option).performClick()
        return this
    }

    fun assertNextQuestionButtonIsDisplayed(): ExamScreenRobot {
        composeRule.onNodeWithText(nextQuestionLabel).assertIsDisplayed()
        return this
    }


    fun assertNextQuestionButtonIsNotDisplayed(): ExamScreenRobot {
        composeRule.onNodeWithText(nextQuestionLabel).assertIsNotDisplayed()
        return this
    }

    fun waitUntilNextQuestionIsDisplayed(currentQuestion: String): ExamScreenRobot {
        runBlocking {
            var isReady = false
            var timeout = 5000L
            val poll = 100L
            while (!isReady || timeout < 0) {
                if (composeRule.onNodeWithText(currentQuestion).isDisplayed()) {
                    delay(poll)
                    timeout -= poll
                } else {
                    isReady = true
                }
            }
        }
        return this
    }

    fun clickOnNextQuestion(): ExamScreenRobot {
        composeRule.onNodeWithText(nextQuestionLabel).performClick()
        return this
    }

    fun assertFinishExamButtonIsDisplayed(): ExamScreenRobot {
        composeRule.onNodeWithText(finishExamLabel).assertIsDisplayed()
        return this
    }

    fun clickOnFinishExam(): ExamBySubjectScreenRobot {
        composeRule.onNodeWithText(finishExamLabel).performClick()
        return ExamBySubjectScreenRobot(composeRule)
    }

    fun assertCategoryIsDisplayed(category: ExamCategory): ExamScreenRobot {
        composeRule.onNodeWithText(category.name).assertIsDisplayed()
        return this
    }
}