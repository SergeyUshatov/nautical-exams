package com.sergius.nautical.exams.settings

import com.sergius.core.domain.exam.ExamSubject
import com.sergius.nautical.exams.UiTestBase
import com.sergius.nautical.exams.ext.truth.QuestionsSubject
import com.sergius.nautical.exams.ext.waiUntilQuestionsSynced
import com.sergius.nautical.exams.robots.SettingsScreenRobot
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Ignore
import org.junit.Test

class SyncQuestionsUiTest: UiTestBase() {

    @Before
    fun setUp() {
        settingsScreenRobot = SettingsScreenRobot(composeRule)
    }

    @Ignore("This method not ready yet, need to cleanup db before sync")
    @Test
    fun testSyncQuestions() = runBlocking<Unit> {
        val subject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE
        val listBeforeSync = localDataSource.getQuestionsBySubject(subject)
        QuestionsSubject.Companion.assertThat(listBeforeSync).isEmpty()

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
        QuestionsSubject.Companion.assertThat(listAfterSync).isNotEmpty()
    }
}