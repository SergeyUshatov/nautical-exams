package com.sergius.nautical_exams.settings

import com.google.common.truth.Truth
import com.sergius.common.android_test.truth.ExamCategorySubject
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.nautical_exams.UiTestBase
import com.sergius.nautical_exams.ext.random
import com.sergius.nautical_exams.ext.truth.AppSettingsSubject
import com.sergius.nautical_exams.ext.truth.QuestionsSubject
import com.sergius.nautical_exams.ext.truth.QuestionsWithAnswersSubject
import com.sergius.nautical_exams.ext.waiUntilQuestionsSynced
import com.sergius.nautical_exams.ext.waitUntilProgressReset
import com.sergius.nautical_exams.generators.generateAnswer
import com.sergius.nautical_exams.robots.SettingsScreenRobot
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
        examBySubjectScreenRobot
            .clickOnSettings()
            .assertSignOutDisplayed()
            .clickOnSignOut()
            .assertLoginScreenDisplayed()

        AppSettingsSubject.assertThat(appSettings)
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
        val nextCategory = ExamCategory.random(listOf(initialCategory, ExamCategory.UNDEFINED))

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
    fun testSyncQuestions() = runBlocking<Unit> {
        val subject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE
        val listBeforeSync = localDataSource.getQuestionsBySubject(subject)
        QuestionsSubject.assertThat(listBeforeSync).isEmpty()

        examBySubjectScreenRobot
            .clickOnSettings()
            .assertSyncQuestionsDisplayed()
            .clickOnSyncQuestions()
        waiUntilQuestionsSynced(
            dataSource = localDataSource,
            subject = subject,
            duration = 10
        )

        val listAfterSync = localDataSource.getQuestionsBySubject(subject)
        QuestionsSubject.assertThat(listAfterSync).isNotEmpty()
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
        QuestionsWithAnswersSubject.assertThat(listBeforeReset).isNotEmpty()

        settingsScreenRobot.clickOnResetProgress()
        waitUntilProgressReset(
            dataSource = localDataSource,
            userId = userId
        )

        val listAfterReset = localDataSource.getQuestionsWithAnswers(userId)
        QuestionsWithAnswersSubject.assertThat(listAfterReset).isEmpty()
    }
}