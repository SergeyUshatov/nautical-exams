package com.sergius.nautical_exams.robots

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.exam.presentation.R
import com.sergius.nautical_exams.ExamComposeRule
import com.sergius.nautical_exams.ext.ResourceUtil.getStringResource

class ExamResultRobot(
    private val composeRule: ExamComposeRule
) {
    fun assertExamCategoryIsDisplayed(category: ExamCategory): ExamResultRobot {
        val description = getStringResource(R.string.simulate_exam_title, category.name)
        composeRule.onNodeWithContentDescription(description)
            .assertTextContains(category.name)
        return this
    }

    fun assertResultBoxIsDisplayed(): ExamResultRobot {
        composeRule.onNodeWithContentDescription(getStringResource(R.string.exam_result_box)).isDisplayed()
        return this
    }
}