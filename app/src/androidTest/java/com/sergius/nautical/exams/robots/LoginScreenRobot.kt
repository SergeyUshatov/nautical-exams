package com.sergius.nautical.exams.robots

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiSelector
import com.sergius.auth.presentation.R
import com.sergius.nautical.exams.ExamComposeRule

class LoginScreenRobot(
    private val composeRule: ExamComposeRule
) {
    private val appContext = InstrumentationRegistry.getInstrumentation().targetContext
    private val signInText = appContext.resources.getString(R.string.continue_with_google)
    private val device: UiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    fun loginWithGoogle(): ExamBySubjectScreenRobot {
        composeRule.onNodeWithContentDescription(signInText).performClick()

        val continueButton = device.findObject(UiSelector().text("Continue"))
        if (continueButton.waitForExists(5000)) {
            continueButton.click()
        }

        val continueAs = "Continue as"
        val continueAsButton = device.findObject(UiSelector().textStartsWith(continueAs))
        if (continueAsButton.waitForExists(5000)) {
            continueAsButton.click()
        }

        composeRule.waitForIdle()
        return ExamBySubjectScreenRobot(composeRule)
    }

    fun assertLoginScreenDisplayed(): LoginScreenRobot {
        composeRule.onNodeWithText(signInText).assertIsDisplayed()
        return this
    }


    fun consent(): LoginScreenRobot {
        device.findObject(UiSelector().textContains("Consent"))
            .waitForExists(5000)

        val clickableElements = device.findObjects(By.clazz("android.widget.Button"))
        if (clickableElements.isEmpty()) {
            return this
        }

        clickableElements[clickableElements.size - 2].click()
        return this
    }
}