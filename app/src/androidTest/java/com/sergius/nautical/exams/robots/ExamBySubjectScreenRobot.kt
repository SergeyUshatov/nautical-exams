package com.sergius.nautical.exams.robots

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.filterToOne
import androidx.compose.ui.test.hasAnyChild
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasParent
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onChild
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.SubjectWithStatistics
import com.sergius.core.presentation.ui.displayName
import com.sergius.exam.presentation.R
import com.sergius.nautical.exams.ExamComposeRule
import com.sergius.nautical.exams.ext.ResourceUtil
import com.sergius.nautical.exams.waitUntilAtLeastOneExists2
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalTestApi::class)
class ExamBySubjectScreenRobot(
    private val composeRule: ExamComposeRule
) {
    private var settingsText: String = ResourceUtil.getStringResource(R.string.settings)
    private val simulateExam = ResourceUtil.getStringResource(R.string.simulate_exam)

    fun clickOnSettings(): SettingsScreenRobot {
        composeRule.waitUntilAtLeastOneExists2(hasText(settingsText))
        composeRule.onNodeWithText(settingsText).performClick()
        return SettingsScreenRobot(composeRule)
    }

    fun assertSettingsBottomNavigationDisplayed(): ExamBySubjectScreenRobot {
        composeRule.waitForIdle()
        composeRule.waitUntilAtLeastOneExists2(hasText(settingsText))
        composeRule.onNodeWithText(settingsText).assertIsDisplayed()
        return this
    }

    fun assertAllQuestionsModeButtonIsDisplayed(): ExamBySubjectScreenRobot {
        val allQuestions = ResourceUtil.getStringResource(R.string.all_questions)
        composeRule.waitUntilAtLeastOneExists2(hasText(allQuestions))
        composeRule.onNodeWithText(allQuestions).assertIsDisplayed()
        return this
    }

    fun assertWorkOnMistakesModeDisplayed(): ExamBySubjectScreenRobot {
        val workOnMistakes = ResourceUtil.getStringResource(R.string.work_on_mistakes)
        composeRule.waitUntilAtLeastOneExists2(hasText(workOnMistakes))
        composeRule.onNodeWithText(workOnMistakes).assertIsDisplayed()
        return this
    }

    fun assertSelectedCategoryDisplayed(expectedCategory: ExamCategory): ExamBySubjectScreenRobot {
        composeRule.onNodeWithText(expectedCategory.name).assertIsDisplayed()
        return this
    }

    fun assertSelectSubjectIsDisplayed(): ExamBySubjectScreenRobot {
        composeRule.onNodeWithText(ResourceUtil.getStringResource(R.string.select_subject)).assertIsDisplayed()
        return this
    }

    private fun getContentDescription(statistics: SubjectWithStatistics) = ResourceUtil.getStringResource(
        R.string.card_subject_statistics,
        statistics.subject.displayName(composeRule.activity.applicationContext)
    )

    fun assertSubjectStatsDisplayed(statistics: SubjectWithStatistics): ExamBySubjectScreenRobot {
        composeRule.waitForIdle()
        val label = getContentDescription(statistics)
        composeRule.onNodeWithContentDescription(label).assertIsDisplayed()
        return this
    }

    fun assertUnansweredProgress(statistics: SubjectWithStatistics): ExamBySubjectScreenRobot {
        composeRule
            .onAllNodesWithContentDescription(
                label = ResourceUtil.getStringResource(R.string.unanswered_stat),
                useUnmergedTree = true
            )
            .filterToOne(hasParent(hasContentDescription(getContentDescription(statistics))))
            .assertIsDisplayed()
            .onChild()
            .assertTextContains("${statistics.unansweredQuestions}/${statistics.totalQuestions}")

        return this
    }

    fun assertCorrectProgress(statistics: SubjectWithStatistics): ExamBySubjectScreenRobot {
        composeRule
            .onAllNodesWithContentDescription(
                label = ResourceUtil.getStringResource(R.string.correct_answers_stat),
                useUnmergedTree = true
            )
            .filterToOne(hasParent(hasContentDescription(getContentDescription(statistics))))
            .assertIsDisplayed()
            .onChild()
            .assertTextContains("${statistics.correctAnswers}/${statistics.totalQuestions}")

        return this
    }

    fun assertIncorrectProgress(statistics: SubjectWithStatistics): ExamBySubjectScreenRobot {
        composeRule
            .onAllNodesWithContentDescription(
                label = ResourceUtil.getStringResource(R.string.incorrect_answers_stat),
                useUnmergedTree = true
            )
            .filterToOne(hasParent(hasContentDescription(getContentDescription(statistics))))
            .assertIsDisplayed()
            .onChild()
            .assertTextContains("${statistics.incorrectAnswers}/${statistics.totalQuestions}")

        return this
    }

    fun assertCompletionPercentage(statistics: SubjectWithStatistics): ExamBySubjectScreenRobot {
        composeRule
            .onAllNodesWithContentDescription(getContentDescription(statistics))
            .filterToOne(hasClickAction())
            .assertTextContains("${statistics.completionPercentage} %")
        return this
    }

    fun assertHasNoCorrectProgress(statistics: SubjectWithStatistics): ExamBySubjectScreenRobot {
        composeRule
            .onAllNodesWithContentDescription(
                label = getContentDescription(statistics),
                useUnmergedTree = true
            )
            .filterToOne(hasAnyChild(hasContentDescription(ResourceUtil.getStringResource(R.string.correct_answers_stat))))
            .assertIsNotDisplayed()

        return this
    }

    fun assertHasNoIncorrectProgress(statistics: SubjectWithStatistics): ExamBySubjectScreenRobot {
        composeRule
            .onAllNodesWithContentDescription(
                label = getContentDescription(statistics),
                useUnmergedTree = true
            )
            .filterToOne(hasAnyChild(hasContentDescription(ResourceUtil.getStringResource(R.string.incorrect_answers_stat))))
            .assertIsNotDisplayed()

        return this
    }

    fun assertHasStatIcon(statistics: SubjectWithStatistics): ExamBySubjectScreenRobot {
        composeRule
            .onAllNodesWithContentDescription(
                label = ResourceUtil.getStringResource(R.string.subject_statistics_icon),
                useUnmergedTree = true
            )
            .filterToOne(hasParent(hasContentDescription(getContentDescription(statistics))))
            .assertIsDisplayed()

        return this
    }

    fun assertHasStatTitle(statistics: SubjectWithStatistics): ExamBySubjectScreenRobot {
        composeRule.onNodeWithText(
            statistics.subject.displayName(composeRule.activity.applicationContext)
        )
            .assertIsDisplayed()
        return this
    }

    fun assertHasNoUnansweredProgress(statistics: SubjectWithStatistics): ExamBySubjectScreenRobot {
        composeRule
            .onAllNodesWithContentDescription(
                label = getContentDescription(statistics),
                useUnmergedTree = true
            )
            .filterToOne(hasAnyChild(hasContentDescription(ResourceUtil.getStringResource(R.string.unanswered_stat))))
            .assertIsNotDisplayed()

        return this
    }

    fun clickOnSubject(subject: ExamSubject): ExamScreenRobot {
        composeRule.waitForIdle()
        val subjectDisplayName = subject.displayName(composeRule.activity.applicationContext)
        runBlocking {
            var isReady = false
            var timeout = 5000L
            val poll = 100L
            while (!isReady || timeout < 0) {
                if (composeRule.onAllNodesWithText(subjectDisplayName).fetchSemanticsNodes().size > 1) {
                    delay(poll.milliseconds)
                    timeout -= poll
                } else {
                    isReady = true
                }
            }
        }
        composeRule.onNodeWithText(text = subjectDisplayName).performClick()
        return ExamScreenRobot(composeRule)
    }

    fun assertSubjectDisplayed(subject: ExamSubject): ExamBySubjectScreenRobot {
        composeRule.waitForIdle()
        composeRule.onNodeWithText(
            subject.displayName(composeRule.activity.applicationContext)
        )
            .assertIsDisplayed()
        return this
    }

    fun clickOnSimulateExam(): SimulateExamOverviewScreenRobot {
        composeRule.onNodeWithText(simulateExam).performClick()
        composeRule.waitForIdle()
        return SimulateExamOverviewScreenRobot(composeRule)
    }

}