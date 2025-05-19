package com.sergius.exam.presentation.exams_by_subject_overview

import com.sergius.common.test.MainCoroutineExtension
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.SubjectWithStatistics
import com.sergius.exam.domain.ExamSubjectStatisticsUi
import com.sergius.exam.fakes.AppSettingsFake
import com.sergius.exam.fakes.ExamRepositoryFake
import com.sergius.exam.truth.extension.ExamSubjectStatisticsUiSubject
import com.sergius.exam.truth.extension.SubjectWithStatisticsSubject
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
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

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(MainCoroutineExtension::class)
class ExamsBySubjectOverviewViewModelTest {
        private var examRepo: ExamRepository = mockk(relaxed = true)
    private var appSettings: AppSettings = mockk()
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
    private val coroutineScope = CloseableCoroutineScope(SupervisorJob() + testDispatcher)

//    private var examRepo: ExamRepository = ExamRepositoryFake()
//    private var appSettings: AppSettings = AppSettingsFake()

    private lateinit var viewmodel: ExamsBySubjectOverviewViewModel

    @BeforeEach
    fun setup() {
        coEvery { appSettings.getCurrentUserId() } returns "1"
        viewmodel = ExamsBySubjectOverviewViewModel(examRepo, appSettings, testDispatcher, coroutineScope)
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `test get statistics ui`() = runTest {
        val expectedCategory = ExamCategory.PER
        val id = "1"
        val totalQuestions = 10
        val correctAnswers = 6
        val incorrectAnswers = 3
        val perStatistics: List<SubjectWithStatistics> = ExamSubject.Companion.perSubjects().map {
            SubjectWithStatistics(id, it, totalQuestions, correctAnswers, incorrectAnswers)
        }

        coEvery { appSettings.getSelectedCategory() } returns expectedCategory
        coEvery { examRepo.getQuestionSubjectsWithStatistics(any(), any()) } returns perStatistics

        viewmodel.fetchCurrentCategorySubjects()
        advanceUntilIdle()
        val expectedStatistics = perStatistics.map { ExamSubjectStatisticsUi(subjectWithStats = it) }
        val actualStatistics = viewmodel.getStatistics()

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
    fun `test get selected sub mode has value by default`() = runTest {
        val subMode = viewmodel.selectedSubMode

        Assertions.assertNotNull(subMode)
        Assertions.assertEquals(ExamSubMode.ALL_QUESTIONS, subMode)
    }

    @Test
    fun `test selected sub mode updated`() = runTest {
        viewmodel.setCurrentSubMode(ExamSubMode.WORK_ON_MISTAKES)
        advanceUntilIdle()

        val subMode = viewmodel.selectedSubMode

        Assertions.assertNotNull(subMode)
        Assertions.assertEquals(ExamSubMode.WORK_ON_MISTAKES, subMode)
    }

    @Test
    fun `test selected category initialized with default value`() = runTest {
        val category = viewmodel.selectedCategory

        Assertions.assertNotNull(category)
        Assertions.assertEquals(ExamCategory.UNDEFINED, category)
    }

    @Test
    fun `test selected category ui initialized by default`() = runTest {
        val category = viewmodel.getCategoryUi()

        Assertions.assertNotNull(category)
        Assertions.assertEquals(ExamCategory.UNDEFINED, category.category)
        Assertions.assertTrue(category.selected)
    }

    @Test
    fun `test selected subject updated`() = runTest {
        val initialSubject = viewmodel.chosenSubject
        Assertions.assertTrue(initialSubject.isEmpty())

        val expectedSubject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE
        viewmodel.setSelectedSubject(expectedSubject)
        advanceUntilIdle()

        val actualSubject = viewmodel.chosenSubject

        Assertions.assertNotNull(actualSubject)
        Assertions.assertEquals(expectedSubject.title, actualSubject)
    }

    @Test
    fun `test selected category updated from app settings`() = runTest {
        val expectedCategory = ExamCategory.PER
        coEvery { appSettings.getSelectedCategory() } returns expectedCategory

        viewmodel.fetchCurrentCategorySubjects()
        advanceUntilIdle()

        val category = viewmodel.selectedCategory

        Assertions.assertNotNull(category)
        Assertions.assertEquals(expectedCategory, category)
    }


    @ParameterizedTest(name = "- {0}")
    @MethodSource("subjectStatsTestData")
    fun `test subject statistics updated`(description: String, category: ExamCategory, statistics: List<SubjectWithStatistics>) = runTest {
        coEvery { appSettings.getSelectedCategory() } returns category
        coEvery { examRepo.getQuestionSubjectsWithStatistics(any(), any()) } returns statistics

        viewmodel.fetchCurrentCategorySubjects()
        advanceUntilIdle()
        val subjectsStats = viewmodel.subjectsStats

        Assertions.assertNotNull(subjectsStats)
        if (category == ExamCategory.UNDEFINED) {
            Assertions.assertTrue(subjectsStats.isEmpty())
        } else {
            Assertions.assertTrue(subjectsStats.isNotEmpty())
            subjectsStats.forEach {
                val foundStat = statistics.find { stat -> stat.subject == it.subject }
                SubjectWithStatisticsSubject.Companion.assertThat(foundStat).isNotNull()
                SubjectWithStatisticsSubject.Companion.assertThat(it)
                    .hasId(foundStat!!.id)
                    .hasSubject(foundStat.subject)
                    .hasTotalQuestions(foundStat.totalQuestions)
                    .hasCorrectAnswers(foundStat.correctAnswers)
                    .hasIncorrectAnswers(foundStat.incorrectAnswers)
                    .hasUnansweredQuestions(foundStat.totalQuestions - foundStat.correctAnswers - foundStat.incorrectAnswers)
                    .hasCompletionPercentage((foundStat.correctAnswers * 100) / foundStat.totalQuestions)
            }
        }
    }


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