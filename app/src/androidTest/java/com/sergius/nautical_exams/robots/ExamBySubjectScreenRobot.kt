package com.sergius.nautical_exams.robots

import android.content.Context
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.sergius.nautical_exams.Constants
import com.sergius.nautical_exams.ExamComposeRule


@OptIn(ExperimentalTestApi::class)
class ExamBySubjectScreenRobot(
    private val composeRule: ExamComposeRule
) {
    private var appContext: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private var settingsText: String = appContext.resources.getString(com.sergius.exam.presentation.R.string.settings)

    fun clickOnSettings(): SettingsScreenRobot {
        composeRule.waitUntilAtLeastOneExists(hasText(settingsText), Constants.TIMEOUT)
        composeRule.onNodeWithText(settingsText).performClick()
        return SettingsScreenRobot(composeRule)
    }

    fun assertSettingsBottomNavigationDisplayed(): ExamBySubjectScreenRobot {
        composeRule.waitForIdle()
        composeRule.waitUntilAtLeastOneExists(hasText(settingsText), Constants.TIMEOUT)
        composeRule.onNodeWithText(settingsText).assertIsDisplayed()
        return this
    }
}