package com.sergius.nautical_exams.robots

import androidx.compose.ui.semantics.SemanticsProperties.Text
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.printToLog
import androidx.test.platform.app.InstrumentationRegistry
import com.google.common.truth.Truth.assertThat
import com.sergius.common.android_test.truth.ExamCategorySubject
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.exam.presentation.R
import com.sergius.nautical_exams.Constants
import com.sergius.nautical_exams.ExamComposeRule
import com.sergius.nautical_exams.ext.ResourceUtil.getStringResource


@OptIn(ExperimentalTestApi::class)
class SettingsScreenRobot(
    private val composeRule: ExamComposeRule
) {
    private val appContext = InstrumentationRegistry.getInstrumentation().targetContext
    private val signOut = appContext.resources.getString(com.sergius.exam.presentation.R.string.sign_out)
    private val syncQuestions = appContext.resources.getString(com.sergius.exam.presentation.R.string.sync_questions)
    private val resetProgress = appContext.resources.getString(com.sergius.exam.presentation.R.string.reset_progress)
    private val selectedCategory = appContext.resources.getString(com.sergius.exam.presentation.R.string.selected_category)

    fun assertSignOutDisplayed(): SettingsScreenRobot {
        composeRule.waitUntilAtLeastOneExists(hasText(signOut), Constants.TIMEOUT)
        composeRule.onNodeWithText(signOut).assertIsDisplayed()
        return this
    }

    fun assertSyncQuestionsDisplayed(): SettingsScreenRobot {
        composeRule.waitUntilAtLeastOneExists(hasText(syncQuestions), Constants.TIMEOUT)
        composeRule.onNodeWithText(syncQuestions).assertIsDisplayed()
        return this
    }

    fun assertResetProgressDisplayed(): SettingsScreenRobot {
        composeRule.waitUntilAtLeastOneExists(hasText(resetProgress), Constants.TIMEOUT)
        composeRule.onNodeWithText(resetProgress).assertIsDisplayed()
        return this
    }

    fun assertSelectedCategoryDisplayed(): SettingsScreenRobot {
        composeRule.waitUntilAtLeastOneExists(hasText(selectedCategory), Constants.TIMEOUT)
        val node = composeRule.onNodeWithText(selectedCategory)
        node.assertIsDisplayed()

        val texts = node.fetchSemanticsNode().config.getOrElse(Text) { listOf() }
        assertThat(texts).isNotEmpty()

        val currentCategory = texts.last().toString()
        val categories = ExamCategory.entries
            .minus(ExamCategory.UNDEFINED)
            .map { it.name }
        assertThat(currentCategory).isIn(categories)

        return this
    }

    fun clickOnSelectCategory(): SettingsScreenRobot {
        composeRule.onNodeWithText(selectedCategory).performClick()
        return this
    }

    fun assertCategoryDropdownDisplayed(): SettingsScreenRobot {
        ExamCategory.entries
            .minus(ExamCategory.UNDEFINED)
            .forEach {
                composeRule.onNodeWithTag("item_${it.name}").assertIsDisplayed()
            }

        composeRule.onNodeWithText(ExamCategory.UNDEFINED.name).assertIsNotDisplayed()

        return this
    }

    fun clickOnCategory(category: ExamCategory): SettingsScreenRobot {
        composeRule.onNodeWithText(category.name).performClick()
        return this
    }

    fun assertSelectedCategoryDisplayed(expectedCategory: ExamCategory): SettingsScreenRobot {
        composeRule.waitUntilAtLeastOneExists(hasText(selectedCategory), Constants.TIMEOUT)
        val node = composeRule.onNodeWithText(selectedCategory)
        node.assertIsDisplayed()

        val texts = node.fetchSemanticsNode().config.getOrElse(Text) { listOf() }
        assertThat(texts).isNotEmpty()

        val selectedCategory = ExamCategory.valueOf(texts.last().toString())
        ExamCategorySubject.assertThat(selectedCategory).isEqualTo(expectedCategory)

        return this
    }

    fun clickOnSignOut(): LoginScreenRobot {
        composeRule.onNodeWithText(signOut).performClick()
        composeRule.waitForIdle()
        return LoginScreenRobot(composeRule)
    }

    fun clickOnSyncQuestions(): SettingsScreenRobot {
        composeRule.onNodeWithText(syncQuestions).performClick()
        composeRule.waitForIdle()
        return this
    }

    fun clickOnResetProgress(): SettingsScreenRobot {
        composeRule.onNodeWithText(resetProgress).performClick()
        return this
    }

    fun clickOnExamBySubject(): ExamBySubjectScreenRobot {
        var description = getStringResource(R.string.test_by_subject)
        composeRule.onNodeWithContentDescription(label = description, useUnmergedTree = true).performClick()
        return ExamBySubjectScreenRobot(composeRule)
    }
}