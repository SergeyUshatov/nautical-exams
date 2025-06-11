package com.sergius.nautical.exams.robots

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiSelector
import com.sergius.auth.presentation.R
import com.sergius.nautical.exams.ExamComposeRule

class LoginScreenRobot(
    private val composeRule: ExamComposeRule
) {
    private val appContext = InstrumentationRegistry.getInstrumentation().targetContext
    private val signInText = appContext.resources.getString(R.string.sign_in_with_google)

    fun loginWithGoogle(): ExamBySubjectScreenRobot {
        composeRule.onNodeWithText(signInText).performClick()

        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        device.findObject(UiSelector().text("Continue")).click()

        val continueAs = "Continue as"
        val continueAsExists = device.findObject(UiSelector().textStartsWith(continueAs)).exists()
        if (continueAsExists) {
            device.findObject(UiSelector().textStartsWith(continueAs)).click()
        }

        composeRule.waitForIdle()
        return ExamBySubjectScreenRobot(composeRule)
    }

    fun assertLoginScreenDisplayed(): LoginScreenRobot {
        composeRule.onNodeWithText(signInText).assertIsDisplayed()
        return this
    }
}