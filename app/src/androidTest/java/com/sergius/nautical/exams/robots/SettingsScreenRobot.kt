package com.sergius.nautical.exams.robots

import androidx.compose.ui.semantics.SemanticsProperties.Text
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import com.sergius.common.android_test.truth.ExamCategorySubject
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.exam.presentation.R
import com.sergius.nautical.exams.Constants
import com.sergius.nautical.exams.ExamComposeRule
import com.sergius.nautical.exams.ext.ResourceUtil

@OptIn(ExperimentalTestApi::class)
class SettingsScreenRobot(
    private val composeRule: ExamComposeRule
) {
    private val signOut = ResourceUtil.getStringResource(R.string.sign_out)
    private val syncQuestions = ResourceUtil.getStringResource(R.string.sync_questions)
    private val resetProgress = ResourceUtil.getStringResource(R.string.reset_progress)
    private val selectedCategory = ResourceUtil.getStringResource(R.string.selected_category)
    private val testBySubjectLabel = ResourceUtil.getStringResource(R.string.test_by_subject)
    private val simulateExam = ResourceUtil.getStringResource(R.string.simulate_exam)

    fun assertSignOutDisplayed(): SettingsScreenRobot {
        composeRule.waitUntilAtLeastOneExists(hasText(signOut), Constants.Companion.TIMEOUT)
        composeRule.onNodeWithText(signOut).assertIsDisplayed()
        return this
    }

    fun assertSyncQuestionsDisplayed(): SettingsScreenRobot {
        composeRule.waitUntilAtLeastOneExists(hasText(syncQuestions), Constants.Companion.TIMEOUT)
        composeRule.onNodeWithText(syncQuestions).assertIsDisplayed()
        return this
    }

    fun assertResetProgressDisplayed(): SettingsScreenRobot {
        composeRule.waitUntilAtLeastOneExists(hasText(resetProgress), Constants.Companion.TIMEOUT)
        composeRule.onNodeWithText(resetProgress).assertIsDisplayed()
        return this
    }

    fun assertSelectedCategoryDisplayed(): SettingsScreenRobot {
        composeRule.waitUntilAtLeastOneExists(hasText(selectedCategory), Constants.Companion.TIMEOUT)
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
        composeRule.waitUntilAtLeastOneExists(hasText(selectedCategory), Constants.Companion.TIMEOUT)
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
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription(label = testBySubjectLabel, useUnmergedTree = true).performClick()
        return ExamBySubjectScreenRobot(composeRule)
    }

    fun clickOnSimulateExam(): SimulateExamOverviewScreenRobot {
        composeRule.onNodeWithText(simulateExam).performClick()
        composeRule.waitForIdle()
        return SimulateExamOverviewScreenRobot(composeRule)
    }
}