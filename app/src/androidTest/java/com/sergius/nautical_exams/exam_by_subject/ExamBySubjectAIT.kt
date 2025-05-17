package com.sergius.nautical_exams.exam_by_subject

import com.sergius.common.android_test.KoinTestRule
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.LocalExamDataSource
import com.sergius.core.domain.exam.RemoteExamDataSource
import com.sergius.core.domain.exam.User
import com.sergius.core.domain.util.map
import com.sergius.exam.presentation.exam_by_subject.ExamBySubjectViewModel
import com.sergius.nautical_exams.di.testAppModule
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.koin.test.KoinTest
import org.koin.test.get

class ExamBySubjectAIT: KoinTest {
    private val testModules = listOf(
        testAppModule,
    )

    @get:Rule
    val koinTestRule = KoinTestRule(testModules)

    private lateinit var examRepo: ExamRepository
    private lateinit var appSettings: AppSettings
    private lateinit var localExamDataSource: LocalExamDataSource
    private val externalUserId = "12345"
    private lateinit var userId: String

    private lateinit var viewmodel: ExamBySubjectViewModel
    private var remoteExamDataSource: RemoteExamDataSource = mockk(relaxed = true)

    @Before
    fun setup() {
        appSettings = get<AppSettings>()
        examRepo = get<ExamRepository>()
        localExamDataSource = get<LocalExamDataSource>()
        viewmodel = ExamBySubjectViewModel(examRepo, appSettings)

        runBlocking {
            appSettings.saveCurrentUserId(externalUserId)
            localExamDataSource.upsertUser(User(externalId = externalUserId))
                .map { userId = it }
        }
    }

    @Test
    fun testExamBySubject() {

    }
}