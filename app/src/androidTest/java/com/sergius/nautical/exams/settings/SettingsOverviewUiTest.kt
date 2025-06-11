package com.sergius.nautical.exams.settings

import com.google.common.truth.Truth
import com.sergius.common.android_test.truth.ExamCategorySubject
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.nautical.exams.UiTestBase
import com.sergius.nautical.exams.ext.random
import com.sergius.nautical.exams.ext.truth.AppSettingsSubject
import com.sergius.nautical.exams.ext.truth.QuestionsWithAnswersSubject
import com.sergius.nautical.exams.ext.waiUntilQuestionsSynced
import com.sergius.nautical.exams.ext.waitUntilProgressReset
import com.sergius.nautical.exams.generators.generateAnswer
import com.sergius.nautical.exams.robots.SettingsScreenRobot
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test

class SettingsOverviewUiTest: UiTestBase() {

    @Before
    fun setUp() {
        settingsScreenRobot = SettingsScreenRobot(composeRule)
    }

    @Test
    fun testUserIsSignedIn() = runBlocking<Unit> {
        Truth.assertThat(appSettings.getCurrentUserId()).isNotEmpty()
    }

    @Test
    fun testSettingsSignOut() = runBlocking<Unit> {
        AppSettingsSubject.Companion.assertThat(appSettings)
            .hasCurrentUserId()

        examBySubjectScreenRobot
            .clickOnSettings()
            .assertSignOutDisplayed()
            .clickOnSignOut()
            .assertLoginScreenDisplayed()

        AppSettingsSubject.Companion.assertThat(appSettings)
            .hasNoCurrentUserId()
    }

    @Test
    fun testSettingsItemsDisplayed() = runBlocking<Unit> {
        examBySubjectScreenRobot
            .clickOnSettings()
            .assertSignOutDisplayed()
            .assertSyncQuestionsDisplayed()
            .assertResetProgressDisplayed()
            .assertSelectedCategoryDisplayed()
    }

    @Test
    fun testCategorySelect() = runBlocking<Unit> {
        var initialCategory = appSettings.getSelectedCategory()
        val nextCategory = ExamCategory.Companion.random(listOf(initialCategory, ExamCategory.UNDEFINED))

        examBySubjectScreenRobot
            .clickOnSettings()
            .assertSelectedCategoryDisplayed()
            .clickOnSelectCategory()
            .assertCategoryDropdownDisplayed()
            .clickOnCategory(nextCategory)
            .assertSelectedCategoryDisplayed(nextCategory)

        val currentCategory = appSettings.getSelectedCategory()
        ExamCategorySubject.assertThat(currentCategory)
            .isNot(initialCategory)
            .isEqualTo(nextCategory)
    }

    @Test
    fun testResetProgress() = runBlocking<Unit> {
        examBySubjectScreenRobot
            .clickOnSettings()
            .assertSyncQuestionsDisplayed()
            .clickOnSyncQuestions()

        val subject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE
        waiUntilQuestionsSynced(
            dataSource = localDataSource,
            subject = subject
        )

        val userId = appSettings.getCurrentUserId()
        val question = localDataSource.getQuestionsBySubject(subject).random()
        val examResultId = "54321"
        val answer = generateAnswer(userId = userId, questionId = question.id!!, examResultId = examResultId)
        localDataSource.upsertAnswer(answer)

        val listBeforeReset = localDataSource.getQuestionsWithAnswers(userId)
        QuestionsWithAnswersSubject.Companion.assertThat(listBeforeReset).isNotEmpty()

        settingsScreenRobot.clickOnResetProgress()
        waitUntilProgressReset(
            dataSource = localDataSource,
            userId = userId
        )

        val listAfterReset = localDataSource.getQuestionsWithAnswers(userId)
        QuestionsWithAnswersSubject.Companion.assertThat(listAfterReset).isEmpty()
    }
}