package com.sergius.exam.presentation.exams_by_subject_overview

import app.cash.turbine.test
import com.sergius.admob.data.IInterstitialAdManager
import com.sergius.common.test.MainCoroutineExtension
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.exam.fakes.AdMobManagerFake
import com.sergius.exam.fakes.AppSettingsFake
import com.sergius.exam.fakes.ExamRepositoryFake
import com.sergius.exam.truth.extension.ExamSubjectStatisticsUiSubject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(MainCoroutineExtension::class)
class ExamsBySubjectOverviewViewModelTest {

    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
    private val coroutineScope = CloseableCoroutineScope(SupervisorJob() + testDispatcher)

    private var examRepo: ExamRepository = ExamRepositoryFake()
    private var appSettings: AppSettings = AppSettingsFake()
    private var adMobManager: IInterstitialAdManager = AdMobManagerFake()

    private lateinit var viewmodel: ExamsBySubjectOverviewViewModel

    @BeforeEach
    fun setup() {
        runBlocking {
            appSettings.saveCurrentUserId("1")
            appSettings.saveSelectedCategory(ExamCategory.PER)
        }
        viewmodel = ExamsBySubjectOverviewViewModel(
            examRepository = examRepo,
            appSettings = appSettings,
            adMobManager = adMobManager,
            dispatcher = testDispatcher,
            coroutineScope = coroutineScope)
    }

    private suspend fun loadStatistics() {
        viewmodel.state.test {
            val state1 = awaitItem()
            assertTrue(state1.isLoading)

            val state2 = awaitItem()
            assertFalse(state2.isLoading)
        }
    }

    @Test
    fun `test get statistics ui`() = runTest(testDispatcher) {
        loadStatistics()

        val actualStatistics = viewmodel.state.value.subjectsStats
        val expectedStatistics = examRepo.getQuestionSubjectsWithStatistics(ExamCategory.PER, appSettings.getCurrentUserId())

        assertNotNull(actualStatistics)
        assertEquals(expectedStatistics.size, actualStatistics.size)
        actualStatistics.forEach {
            ExamSubjectStatisticsUiSubject.Companion.assertThat(it)
                .hasSubjectStatistics(it.subjectWithStats)
                .hasOnClick(it.onClick)
        }
    }

    @Test
    fun `test get sub modes`() = runTest(testDispatcher) {
        loadStatistics()
        val subModes = viewmodel.state.value.subModes
        val expectedSize = ExamSubMode.entries.size
        val actualModes = subModes.map { it.mode }
        val actualSelectedStates = subModes.map { it.selected }

        assertEquals(expectedSize, subModes.size)
        assertTrue(actualModes.contains(ExamSubMode.ALL_QUESTIONS))
        assertTrue(actualModes.contains(ExamSubMode.WORK_ON_MISTAKES))
        assertTrue(actualSelectedStates.contains(false))
        assertTrue(actualSelectedStates.contains(true))
    }

    @Test
    fun `test get selected sub mode has value by default`() = runTest(testDispatcher) {
        loadStatistics()
        val subMode = viewmodel.state.value.subModes
            .firstOrNull { it.selected }
            ?.mode

        assertNotNull(subMode)
        assertEquals(ExamSubMode.ALL_QUESTIONS, subMode)
    }

    @Test
    fun `test selected sub mode updated`() = runTest(testDispatcher) {
        viewmodel.state.test {
            val state1 = awaitItem()
            assertTrue(state1.isLoading)

            val state2 = awaitItem()
            assertFalse(state2.isLoading)

            val selectedMode = state2.subModes.firstOrNull { it.selected }
            val unselectedMode = state2.subModes.firstOrNull { !it.selected }
            assertNotNull(selectedMode)
            assertEquals(ExamSubMode.ALL_QUESTIONS, selectedMode?.mode)

            assertNotNull(unselectedMode)
            assertEquals(ExamSubMode.WORK_ON_MISTAKES, unselectedMode?.mode)

            unselectedMode?.onClick()
            val state3 = awaitItem()
            val selectedMode2 = state3.subModes.firstOrNull { it.selected }
            val unselectedMode2 = state3.subModes.firstOrNull { !it.selected }
            assertNotNull(selectedMode)
            assertEquals(ExamSubMode.WORK_ON_MISTAKES, selectedMode2?.mode)

            assertNotNull(unselectedMode)
            assertEquals(ExamSubMode.ALL_QUESTIONS, unselectedMode2?.mode)
        }
    }

    @Test
    fun `test selected category initialized with value in app settings`() = runTest(testDispatcher) {
        viewmodel.state.test {
            val state1 = awaitItem()
            assertTrue(state1.isLoading)
            assertEquals(ExamCategory.UNDEFINED, state1.categoryUi.category)

            val state2 = awaitItem()
            assertFalse(state2.isLoading)
            assertEquals(ExamCategory.PER, state2.categoryUi.category)
        }
    }
}