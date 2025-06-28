package com.sergius.exam.presentation.exams_by_subject_overview

import app.cash.turbine.test
import com.sergius.common.test.MainCoroutineExtension
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamCategorySubjects
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.core.domain.exam.SubjectWithStatistics
import com.sergius.exam.fakes.AdMobManagerFake
import com.sergius.exam.fakes.AppSettingsFake
import com.sergius.exam.fakes.ExamRepositoryFake
import com.sergius.exam.truth.extension.ExamSubjectStatisticsUiSubject
import com.sergius.admob.data.IInterstitialAdManager
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.provider.Arguments
import java.util.stream.Stream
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

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    private suspend fun loadStatistics() {
        viewmodel.isLoading.test {
            val emission1 = awaitItem()
            assertFalse(emission1)
            viewmodel.start()

            val emission2 = awaitItem()
            assertTrue(emission2)

            val emission3 = awaitItem()
            assertFalse(emission3)
        }
    }

    @Test
    fun `test get statistics ui`() = runTest(testDispatcher) {
        loadStatistics()

        val actualStatistics = viewmodel.getStatistics()
        val expectedStatistics = examRepo.getQuestionSubjectsWithStatistics(ExamCategory.PER, appSettings.getCurrentUserId())

        Assertions.assertNotNull(actualStatistics)
        Assertions.assertEquals(expectedStatistics.size, actualStatistics.size)
        actualStatistics.forEach {
            ExamSubjectStatisticsUiSubject.Companion.assertThat(it)
                .hasSubjectStatistics(it.subjectWithStats)
                .hasOnClick(it.onClick)
        }
    }

    @Test
    fun `test get sub modes`() = runTest {
        val subModes = viewmodel.getSubModes()
        val expectedSize = ExamSubMode.entries.size
        val actualModes = subModes.map { it.mode }
        val actualSelectedStates = subModes.map { it.selected }

        Assertions.assertEquals(expectedSize, subModes.size)
        Assertions.assertTrue(actualModes.contains(ExamSubMode.ALL_QUESTIONS))
        Assertions.assertTrue(actualModes.contains(ExamSubMode.WORK_ON_MISTAKES))
        Assertions.assertTrue(actualSelectedStates.contains(false))
        Assertions.assertTrue(actualSelectedStates.contains(true))
    }

    @Test
    fun `test get selected sub mode has value by default`() = runTest(testDispatcher) {
        val subMode = viewmodel.selectedSubMode

        Assertions.assertNotNull(subMode)
        Assertions.assertEquals(ExamSubMode.ALL_QUESTIONS, subMode)
    }

    @Test
    fun `test selected sub mode updated`() = runTest(testDispatcher) {
        viewmodel.setCurrentSubMode(ExamSubMode.WORK_ON_MISTAKES)
        advanceUntilIdle()

        val subMode = viewmodel.selectedSubMode

        Assertions.assertNotNull(subMode)
        Assertions.assertEquals(ExamSubMode.WORK_ON_MISTAKES, subMode)
    }

    @Test
    fun `test selected category initialized with default value`() = runTest(testDispatcher) {
        val category = viewmodel.selectedCategory

        Assertions.assertNotNull(category)
        Assertions.assertEquals(ExamCategory.UNDEFINED, category)
    }

    @Test
    fun `test selected category ui initialized by default`() = runTest(testDispatcher) {
        val category = viewmodel.getCategoryUi()

        Assertions.assertNotNull(category)
        Assertions.assertEquals(ExamCategory.UNDEFINED, category.category)
        Assertions.assertTrue(category.selected)
    }

    @Test
    fun `test selected category updated from app settings`() = runTest(testDispatcher) {
        loadStatistics()
        val expectedCategory = ExamCategory.PER
        val category = viewmodel.selectedCategory

        Assertions.assertNotNull(category)
        Assertions.assertEquals(expectedCategory, category)
    }

    companion object {
        @JvmStatic
        fun subjectStatsTestData(): Stream<Arguments> {
            val id = "1"
            val totalQuestions = 10
            val correctAnswers = 6
            val incorrectAnswers = 3
            val pnbStatistics: List<SubjectWithStatistics> = ExamCategorySubjects.PNB.subjects.map {
                SubjectWithStatistics(id, it, totalQuestions, correctAnswers, incorrectAnswers)
            }
            val perStatistics: List<SubjectWithStatistics> = ExamCategorySubjects.PER.subjects.map {
                SubjectWithStatistics(id, it, totalQuestions, correctAnswers, incorrectAnswers)
            }
            val perReducedStatistics: List<SubjectWithStatistics> = ExamCategorySubjects.PER_REDUCED.subjects.map {
                SubjectWithStatistics(id, it, totalQuestions, correctAnswers, incorrectAnswers)
            }
            val pyStatistics: List<SubjectWithStatistics> = ExamCategorySubjects.PY.subjects.map {
                SubjectWithStatistics(id, it, totalQuestions, correctAnswers, incorrectAnswers)
            }
            val cyStatistics: List<SubjectWithStatistics> = ExamCategorySubjects.CY.subjects.map {
                SubjectWithStatistics(id, it, totalQuestions, correctAnswers, incorrectAnswers)
            }
            return Stream.of(
                Arguments.of("PNB statistics", ExamCategory.PNB, pnbStatistics),
                Arguments.of("PER statistics", ExamCategory.PER, perStatistics),
                Arguments.of("PER reduced statistics", ExamCategory.PER_REDUCED, perReducedStatistics),
                Arguments.of("PY statistics", ExamCategory.PY, pyStatistics),
                Arguments.of("CY statistics", ExamCategory.CY, cyStatistics),
                Arguments.of("UNDEFINED statistics", ExamCategory.UNDEFINED, emptyList<SubjectWithStatistics>()),
            )
        }
    }
}