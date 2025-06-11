package com.sergius.nautical.exams.robots

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamStatus
import com.sergius.exam.presentation.R
import com.sergius.nautical.exams.ExamComposeRule
import com.sergius.nautical.exams.ext.ResourceUtil

class ExamResultRobot(
    private val composeRule: ExamComposeRule
) {
    fun assertExamCategoryIsDisplayed(category: ExamCategory): ExamResultRobot {
        val description = ResourceUtil.getStringResource(R.string.simulate_exam_title, category.name)
        composeRule.onNodeWithContentDescription(description)
            .assertTextEquals(category.name)
        return this
    }

    fun assertResultBoxIsDisplayed(): ExamResultRobot {
        composeRule.onNodeWithContentDescription(ResourceUtil.getStringResource(R.string.exam_result_box))
            .assertIsDisplayed()
        return this
    }

    fun assertExamStatusIsDisplayed(): ExamResultRobot {
        composeRule.onNodeWithContentDescription(ResourceUtil.getStringResource(R.string.exam_status))
            .assertIsDisplayed()
        return this
    }

    fun assertExamStatusIs(expectedStatus: ExamStatus): ExamResultRobot {
        val expectedText = ResourceUtil.getStringResource(R.string.exam, expectedStatus.name)
        composeRule.onNodeWithContentDescription(ResourceUtil.getStringResource(R.string.exam_status))
            .assertTextEquals(expectedText)
        return this
    }

    fun assertCorrectAnswersIsDisplayed(): ExamResultRobot {
        composeRule.onNodeWithContentDescription(ResourceUtil.getStringResource(R.string.correct_answers))
            .assertIsDisplayed()
        return this
    }

    fun assertCorrectAnswersCount(correctAnswers: Int, totalAnswers: Int): ExamResultRobot {
        composeRule.onNodeWithContentDescription(ResourceUtil.getStringResource(R.string.correct_of_total))
            .assertTextEquals("$correctAnswers/$totalAnswers")
        return this
    }

    fun assertIncorrectAnswersIsDisplayed(): ExamResultRobot {
        composeRule.onNodeWithContentDescription(ResourceUtil.getStringResource(R.string.incorrect_answers))
            .assertIsDisplayed()
        return this
    }

    fun assertIncorrectAnswersCount(incorrectAnswers: Int, totalAnswers: Int): ExamResultRobot {
        composeRule.onNodeWithContentDescription(ResourceUtil.getStringResource(R.string.incorrect_of_total))
            .assertTextEquals("$incorrectAnswers/$totalAnswers")
        return this
    }

    fun assertShowAnswersButtonIsDisplayed(): ExamResultRobot {
        composeRule.onNodeWithText(ResourceUtil.getStringResource(R.string.show_answers))
            .assertIsDisplayed()
        return this
    }

    fun assertHideAnswersButtonIsDisplayed(): ExamResultRobot {
        composeRule.onNodeWithText(ResourceUtil.getStringResource(R.string.hide_answers))
            .assertIsDisplayed()
        return this
    }

    fun assertAnswersAreDisplayed(): ExamResultRobot {
        composeRule.onNodeWithContentDescription(ResourceUtil.getStringResource(R.string.answer_results_container))
            .assertIsDisplayed()
        return this
    }

    fun assertAnswersAreNotDisplayed(): ExamResultRobot {
        composeRule.onNodeWithContentDescription(ResourceUtil.getStringResource(R.string.answer_results_container))
            .assertIsNotDisplayed()
        return this
    }

    fun scrollToAnswer(questionText: String): ExamResultRobot {
        composeRule.onNodeWithContentDescription(ResourceUtil.getStringResource(R.string.answer_results_container), useUnmergedTree = true)
            .performScrollToNode(hasText(text = questionText, substring = true))
            .assertIsDisplayed()
        return this
    }

    fun clickOnHideAnswers(): ExamResultRobot {
        composeRule.onNodeWithText(ResourceUtil.getStringResource(R.string.hide_answers))
            .performClick()
        return this
    }

    fun clickOnShowAnswers(): ExamResultRobot {
        composeRule.onNodeWithText(ResourceUtil.getStringResource(R.string.show_answers))
            .performClick()
        return this
    }

    fun assertGoBackButtonIsDisplayed(): ExamResultRobot {
        composeRule.onNodeWithText(ResourceUtil.getStringResource(R.string.go_back))
            .assertIsDisplayed()
        return this
    }

    fun clickOnGoBack(): SimulateExamOverviewScreenRobot {
        composeRule.onNodeWithText(ResourceUtil.getStringResource(R.string.go_back))
            .performClick()
        return SimulateExamOverviewScreenRobot(composeRule)
    }

}