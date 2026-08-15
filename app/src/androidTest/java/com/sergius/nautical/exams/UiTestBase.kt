package com.sergius.nautical.exams

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.sergius.auth.data.di.authModule
import com.sergius.common.android_test.KoinTestRule
import com.sergius.core.data.di.coreDataModule
import com.sergius.core.database.di.databaseModule
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.LocalExamDataSource
import com.sergius.exam.presentation.exam_by_subject.di.examBySubjectModule
import com.sergius.nautical.exams.di.testAppModule
import com.sergius.nautical.exams.robots.ExamBySubjectScreenRobot
import com.sergius.nautical.exams.robots.ExamResultRobot
import com.sergius.nautical.exams.robots.LoginScreenRobot
import com.sergius.nautical.exams.robots.SettingsScreenRobot
import com.sergius.nautical.exams.robots.SimulateExamOverviewScreenRobot
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.koin.test.KoinTest
import org.koin.test.get

open class UiTestBase: KoinTest {
    protected val optionsAmount = 4

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val koinTestRule = KoinTestRule(
        listOf(testAppModule, coreDataModule, databaseModule, authModule, examBySubjectModule)
    )

    protected lateinit var appSettings: AppSettings
    protected lateinit var localDataSource: LocalExamDataSource
    protected lateinit var examBySubjectScreenRobot: ExamBySubjectScreenRobot
    protected lateinit var settingsScreenRobot: SettingsScreenRobot
    protected lateinit var simulateExamOverviewScreenRobot: SimulateExamOverviewScreenRobot
    protected lateinit var examResultRobot: ExamResultRobot
    protected lateinit var examRepo: ExamRepository

    @Before
    fun baseSetUp() {
        appSettings = get<AppSettings>()
        localDataSource = get<LocalExamDataSource>()
        examRepo = get<ExamRepository>()

        val userId = runBlocking { appSettings.getCurrentUserId() }
        examBySubjectScreenRobot = if (userId.isEmpty()) {
            LoginScreenRobot(composeRule)
                .consent()
                .loginWithGoogle()
                .assertSettingsBottomNavigationDisplayed()
        } else {
            ExamBySubjectScreenRobot(composeRule)
        }
    }
}