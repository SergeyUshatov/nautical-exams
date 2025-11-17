package com.sergius.exam.presentation.simulate_exam_overview

import app.cash.turbine.test
import com.sergius.admob.data.IInterstitialAdManager
import com.sergius.common.test.MainCoroutineExtension
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamHistory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.fakes.AdMobManagerFake
import com.sergius.exam.fakes.AppSettingsFake
import com.sergius.exam.fakes.ExamRepositoryFake
import com.sergius.exam.presentation.mappers.toExamHistoryUI
import com.sergius.exam.truth.extension.ExamHistoryUISubject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(MainCoroutineExtension::class)
class SimulateExamOverviewViewModelTest {
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
    private val coroutineScope = CloseableCoroutineScope(SupervisorJob() + testDispatcher)

    private val examRepo: ExamRepository = ExamRepositoryFake()
    private val appSettings: AppSettings = AppSettingsFake()
    private val adMobManager: IInterstitialAdManager = AdMobManagerFake()

    private lateinit var viewmodel: SimulateExamOverviewViewModel
    private val testCategory = ExamCategory.PER
    private val expectedCategoryUi = ExamCategoryUi(testCategory)

    @BeforeEach
    fun setup() {
        runBlocking {
            appSettings.saveSelectedCategory(testCategory)
            appSettings.saveCurrentUserId("1")
        }
        viewmodel = SimulateExamOverviewViewModel(
            examRepository = examRepo,
            appSettings = appSettings,
            adMobManager = adMobManager,
            coroutineScope = coroutineScope,
            dispatcher = testDispatcher
        )
    }

    @Test
    fun `test category is undefined by default`() = runTest(testDispatcher) {
        viewmodel.state.test {
            val state1 = awaitItem()
            assertTrue(state1.isLoading)
            assertEquals(ExamCategoryUi(ExamCategory.UNDEFINED,), state1.examCategory)

            val state2 = awaitItem()
            assertFalse(state2.isLoading)
            assertEquals(expectedCategoryUi, state2.examCategory)
        }
    }

    @Test
    fun `test exam history is returned for selected category`() = runTest(testDispatcher) {
        val elementHistory = ExamHistory(
            id = "1",
            category = testCategory,
            correctAnswers = 10,
            totalQuestions = 10,
            date = System.currentTimeMillis()
        )
        val elementHistoryUi = elementHistory.toExamHistoryUI().copy(onClick = {})
        val expectedHistoryList = listOf(elementHistory)

        (examRepo as ExamRepositoryFake).addExamHistory(elementHistory)

        viewmodel.state.test {
            val state1 = awaitItem()
            assertTrue(state1.isLoading)

            val state2 = awaitItem()
            assertFalse(state2.isLoading)

            val actualHistory = state2.history
            assertEquals(expectedCategoryUi, state2.examCategory)
            assertEquals(expectedHistoryList.size, actualHistory.size)
            actualHistory.forEach {
                ExamHistoryUISubject.Companion.assertThat(it)
                    .hasId(elementHistoryUi.id)
                    .hasCorrectAnswers(elementHistoryUi.correctAnswers)
                    .hasTotalQuestions(elementHistoryUi.totalQuestions)
                    .hasStatus(elementHistoryUi.status)
                    .hasDate(elementHistoryUi.date)
            }
        }
    }
}