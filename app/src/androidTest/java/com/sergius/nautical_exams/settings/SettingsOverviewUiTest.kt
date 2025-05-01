package com.sergius.nautical_exams.settings

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.sergius.auth.data.di.authModule
import com.sergius.auth.domain.AuthRepository
import com.sergius.common.android_test.KoinTestRule
import com.sergius.common.android_test.truth.ExamCategorySubject
import com.sergius.core.data.di.coreDataModule
import com.sergius.core.database.di.databaseModule
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.LocalExamDataSource
import com.sergius.exam.presentation.exam_by_subject.di.examBySubjectModule
import com.sergius.nautical_exams.MainActivity
import com.sergius.nautical_exams.di.testAppModule
import com.sergius.nautical_exams.ext.random
import com.sergius.nautical_exams.ext.truth.AppSettingsSubject
import com.sergius.nautical_exams.ext.truth.QuestionsSubject
import com.sergius.nautical_exams.ext.truth.QuestionsWithAnswersSubject
import com.sergius.nautical_exams.ext.truth.UserSubject
import com.sergius.nautical_exams.ext.waiUntilQuestionsSynced
import com.sergius.nautical_exams.ext.waitUntilProgressReset
import com.sergius.nautical_exams.generators.generateAnswer
import com.sergius.nautical_exams.robots.ExamBySubjectScreenRobot
import com.sergius.nautical_exams.robots.LoginScreenRobot
import com.sergius.nautical_exams.robots.SettingsScreenRobot
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.koin.test.KoinTest
import org.koin.test.get

class SettingsOverviewUiTest: KoinTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val koinTestRule = KoinTestRule(
        listOf(testAppModule, coreDataModule, databaseModule, authModule, examBySubjectModule)
    )

    private lateinit var appSettings: AppSettings
    private lateinit var authRepository: AuthRepository
    private lateinit var localDataSource: LocalExamDataSource
    private lateinit var examBySubjectScreenRobot: ExamBySubjectScreenRobot
    private lateinit var settingsScreenRobot: SettingsScreenRobot

    @Before
    fun setUp() {
        appSettings = get<AppSettings>()
        authRepository = get<AuthRepository>()
        localDataSource = get<LocalExamDataSource>()

        val userId = runBlocking { appSettings.getCurrentUserId() }
        examBySubjectScreenRobot = if (userId.isEmpty()) {
            LoginScreenRobot(composeRule)
                .loginWithGoogle()
                .assertSettingsBottomNavigationDisplayed()
        } else {
            ExamBySubjectScreenRobot(composeRule)
        }

        settingsScreenRobot = SettingsScreenRobot(composeRule)
    }

    @Test
    fun testUserIsSignedIn() = runBlocking<Unit> {
        val externalUserId = appSettings.getCurrentUserId()
        val user = localDataSource.getUserByExternalId(externalUserId)

        UserSubject.assertThat(user)
            .hasId()
            .hasExternalId(externalUserId)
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
        settingsScreenRobot = examBySubjectScreenRobot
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
        val subject = ExamSubject.entries.random()
        val listBeforeSync = localDataSource.getQuestionsBySubject(subject)
        QuestionsSubject.assertThat(listBeforeSync).isEmpty()

        examBySubjectScreenRobot
            .clickOnSettings()
            .assertSyncQuestionsDisplayed()
            .clickOnSyncQuestions()
        waiUntilQuestionsSynced(
            dataSource = localDataSource,
            subject = subject
        )

        val listAfterSync = localDataSource.getQuestionsBySubject(subject)
        QuestionsSubject.assertThat(listAfterSync).isNotEmpty()
    }

    @Test
    fun testResetProgress() = runBlocking<Unit> {
        settingsScreenRobot = examBySubjectScreenRobot
            .clickOnSettings()
            .assertSyncQuestionsDisplayed()
            .clickOnSyncQuestions()

        val externalUserId = appSettings.getCurrentUserId()
        val subject = ExamSubject.entries.random()
        waiUntilQuestionsSynced(
            dataSource = localDataSource,
            subject = subject
        )

        val user = localDataSource.getUserByExternalId(externalUserId)
        val question = localDataSource.getQuestionsBySubject(subject).random()
        val examResultId = "54321"
        val answer = generateAnswer(userId = user.id!!, questionId = question.id!!, examResultId = examResultId)
        localDataSource.upsertAnswer(answer)

        val listBeforeReset = localDataSource.getQuestionsWithAnswers(user.id!!)
        QuestionsWithAnswersSubject.assertThat(listBeforeReset).isNotEmpty()

        settingsScreenRobot.clickOnResetProgress()
        waitUntilProgressReset(
            dataSource = localDataSource,
            userId = user.id!!
        )

        val listAfterReset = localDataSource.getQuestionsWithAnswers(user.id!!)
        QuestionsWithAnswersSubject.assertThat(listAfterReset).isEmpty()
    }
}