package com.sergius.exam.presentation.exams_by_subject_overview

import app.cash.turbine.test
import com.sergius.common.test.MainCoroutineExtension
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.SubjectWithStatistics
import com.sergius.exam.fakes.AppSettingsFake
import com.sergius.exam.fakes.ExamRepositoryFake
import com.sergius.exam.fakes.setStatistics
import com.sergius.exam.truth.extension.ExamSubjectStatisticsUiSubject
import com.sergius.exam.truth.extension.SubjectWithStatisticsSubject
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
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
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

    private lateinit var viewmodel: ExamsBySubjectOverviewViewModel

    @BeforeEach
    fun setup() {
        runBlocking {
            appSettings.saveCurrentUserId("1")
            appSettings.saveSelectedCategory(ExamCategory.PER)
        }
        viewmodel = ExamsBySubjectOverviewViewModel(examRepo, appSettings, testDispatcher, coroutineScope)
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
            viewmodel.fetchCurrentCategorySubjects()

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

//    @Test
//    fun `test selected subject updated`() = runTest(testDispatcher) {
//        val initialSubject = viewmodel.chosenSubject
//        Assertions.assertTrue(initialSubject.isEmpty())
//
//        val expectedSubject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE
//        viewmodel.setSelectedSubject(expectedSubject)
//        advanceUntilIdle()
//
//        val actualSubject = viewmodel.chosenSubject
//
//        Assertions.assertNotNull(actualSubject)
//        Assertions.assertEquals(expectedSubject.title, actualSubject)
//    }

    @Test
    fun `test selected category updated from app settings`() = runTest(testDispatcher) {
        val expectedCategory = ExamCategory.PER

        viewmodel.fetchCurrentCategorySubjects()
        advanceUntilIdle()

        val category = viewmodel.selectedCategory

        Assertions.assertNotNull(category)
        Assertions.assertEquals(expectedCategory, category)
    }


//    @ParameterizedTest(name = "- {0}")
//    @MethodSource("subjectStatsTestData")
//    fun `test subject statistics updated`(description: String, category: ExamCategory, statistics: List<SubjectWithStatistics>) = runTest(testDispatcher) {
//        appSettings.saveSelectedCategory(category)
//        examRepo.setStatistics(statistics)
//
//        viewmodel.fetchCurrentCategorySubjects()
//        advanceUntilIdle()
//        val subjectsStats = viewmodel.getStatistics()
//
//        Assertions.assertNotNull(subjectsStats)
//        if (category == ExamCategory.UNDEFINED) {
//            Assertions.assertTrue(subjectsStats.isEmpty())
//        } else {
//            Assertions.assertTrue(subjectsStats.isNotEmpty())
//            subjectsStats.forEach {
//                val foundStat = statistics.find { stat -> stat.subject == it.subject }
//                SubjectWithStatisticsSubject.Companion.assertThat(foundStat).isNotNull()
//                SubjectWithStatisticsSubject.Companion.assertThat(it)
//                    .hasId(foundStat!!.id)
//                    .hasSubject(foundStat.subject)
//                    .hasTotalQuestions(foundStat.totalQuestions)
//                    .hasCorrectAnswers(foundStat.correctAnswers)
//                    .hasIncorrectAnswers(foundStat.incorrectAnswers)
//                    .hasUnansweredQuestions(foundStat.totalQuestions - foundStat.correctAnswers - foundStat.incorrectAnswers)
//                    .hasCompletionPercentage((foundStat.correctAnswers * 100) / foundStat.totalQuestions)
//            }
//        }
//    }


    companion object {
        @JvmStatic
        fun subjectStatsTestData(): Stream<Arguments> {
            val id = "1"
            val totalQuestions = 10
            val correctAnswers = 6
            val incorrectAnswers = 3
            val pnbStatistics: List<SubjectWithStatistics> = ExamSubject.Companion.pnbSubjects().map {
                SubjectWithStatistics(id, it, totalQuestions, correctAnswers, incorrectAnswers)
            }
            val perStatistics: List<SubjectWithStatistics> = ExamSubject.Companion.perSubjects().map {
                SubjectWithStatistics(id, it, totalQuestions, correctAnswers, incorrectAnswers)
            }
            val perReducedStatistics: List<SubjectWithStatistics> = ExamSubject.Companion.perReducedSubjects().map {
                SubjectWithStatistics(id, it, totalQuestions, correctAnswers, incorrectAnswers)
            }
            val pyStatistics: List<SubjectWithStatistics> = ExamSubject.Companion.pySubjects().map {
                SubjectWithStatistics(id, it, totalQuestions, correctAnswers, incorrectAnswers)
            }
            val cyStatistics: List<SubjectWithStatistics> = ExamSubject.Companion.cySubjects().map {
                SubjectWithStatistics(id, it, totalQuestions, correctAnswers, incorrectAnswers)
            }
            return Stream.of(
                Arguments.of("PNB statistics", ExamCategory.PNB, pnbStatistics),
                Arguments.of("PER statistics", ExamCategory.PER, perStatistics),
                Arguments.of("PER reduced statistics", ExamCategory.PER_Reducido, perReducedStatistics),
                Arguments.of("PY statistics", ExamCategory.PY, pyStatistics),
                Arguments.of("CY statistics", ExamCategory.CY, cyStatistics),
                Arguments.of("UNDEFINED statistics", ExamCategory.UNDEFINED, emptyList<SubjectWithStatistics>()),
            )
        }
    }
}