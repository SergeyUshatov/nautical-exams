package com.sergius.nautical_exams.robots

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.exam.presentation.R
import com.sergius.nautical_exams.ExamComposeRule
import com.sergius.nautical_exams.ext.ResourceUtil.getStringResource

@OptIn(ExperimentalTestApi::class)
class SimulateExamOverviewScreenRobot(
    private val composeRule: ExamComposeRule
) {
    private val startExam = getStringResource(R.string.start)
    private val examHistoryLabel = getStringResource(R.string.exam_results_history_item)

    fun assertStartExamButtonIsDisplayed(): SimulateExamOverviewScreenRobot {
        composeRule.onNodeWithText(startExam).assertIsDisplayed()
        return this
    }

    fun assertSelectedCategoryDisplayed(category: ExamCategory): SimulateExamOverviewScreenRobot {
        val description = getStringResource(R.string.simulate_exam_title, category.name)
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
}