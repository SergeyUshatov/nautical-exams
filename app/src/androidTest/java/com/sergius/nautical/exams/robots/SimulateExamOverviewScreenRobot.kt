package com.sergius.nautical.exams.robots

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamStatus
import com.sergius.exam.presentation.R
import com.sergius.nautical.exams.ExamComposeRule
import com.sergius.nautical.exams.ext.ResourceUtil

@OptIn(ExperimentalTestApi::class)
class SimulateExamOverviewScreenRobot(
    private val composeRule: ExamComposeRule
) {
    private val startExam = ResourceUtil.getStringResource(R.string.start)
    private val examHistoryLabel = ResourceUtil.getStringResource(R.string.exam_results_history_item)

    fun assertStartExamButtonIsDisplayed(): SimulateExamOverviewScreenRobot {
        composeRule.onNodeWithText(startExam).assertIsDisplayed()
        return this
    }

    fun assertSelectedCategoryDisplayed(category: ExamCategory): SimulateExamOverviewScreenRobot {
        val description = ResourceUtil.getStringResource(R.string.simulate_exam_title, category.name)
        composeRule.onNodeWithContentDescription(description)
            .assertTextContains(category.name)
        return this
    }

    fun assertNoHistoryResultsDisplayed(): SimulateExamOverviewScreenRobot {
        composeRule.onAllNodesWithContentDescription(examHistoryLabel).assertCountEquals(0)
        return this
    }

    fun clickOnStartExamButton(): ExamScreenRobot {
        composeRule.onNodeWithText(startExam).performClick()
        composeRule.waitForIdle()
        return ExamScreenRobot(composeRule)
    }

    fun assertHistoryItemsAreDisplayed(expectedCount: Int): SimulateExamOverviewScreenRobot {
        composeRule.onAllNodesWithContentDescription(ResourceUtil.getStringResource(R.string.exam_results_history_item))
            .assertCountEquals(expectedCount)
        return this
    }

    fun assertExamHistoryItemStatus(expectedStatus: ExamStatus): SimulateExamOverviewScreenRobot {
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription(ResourceUtil.getStringResource(R.string.exam_status), useUnmergedTree = true)
            .assertTextEquals(expectedStatus.name)
        return this
    }

    fun assertExamHistoryItemCorrectAnswers(correctAnswers: Int, totalQuestions: Int): SimulateExamOverviewScreenRobot {
        composeRule.onNodeWithText(ResourceUtil.getStringResource(R.string.correct_answers_result, correctAnswers, totalQuestions))
            .assertIsDisplayed()
        return this
    }

    fun assertExamHistoryItemDateIsDisplayed(): SimulateExamOverviewScreenRobot {
        composeRule.onNodeWithContentDescription(ResourceUtil.getStringResource(R.string.history_item_date))
            .assertIsDisplayed()
        return this
    }

    fun clickOnHistoryItem(index: Int): ExamResultRobot {
        composeRule.onAllNodesWithContentDescription(ResourceUtil.getStringResource(R.string.exam_results_history_item))[index].performClick()
        return ExamResultRobot(composeRule)
    }
}