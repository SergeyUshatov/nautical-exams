package com.sergius.exam.presentation.simulate_exam_overview

import com.sergius.admob.data.IInterstitialAdManager
import com.sergius.common.test.MainCoroutineExtension
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamHistory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.fakes.AdMobManagerFake
import com.sergius.exam.presentation.mappers.toExamHistoryUI
import com.sergius.exam.truth.extension.ExamHistoryUISubject
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(MainCoroutineExtension::class)
class SimulateExamOverviewViewModelTest {

    private var examRepo: ExamRepository = mockk(relaxed = true)
    private var appSettings: AppSettings = mockk()
    private val adMobManager: IInterstitialAdManager = AdMobManagerFake()

    private lateinit var viewmodel: SimulateExamOverviewViewModel

    @BeforeEach
    fun setup() {
        coEvery { appSettings.getCurrentUserId() } returns "1"
        coEvery { appSettings.getSelectedCategory() } returns ExamCategory.PER
        viewmodel = SimulateExamOverviewViewModel(
            examRepository = examRepo,
            appSettings = appSettings,
            adMobManager = adMobManager
        )
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Disabled
    @Test
    fun `test category is undefined by default`() = runTest {
        val expectedCategoryUi = ExamCategoryUi(
            category = ExamCategory.UNDEFINED,
            selected = true
        )
        val actualCategoryUi = viewmodel.getCategoryUi()
        Assertions.assertEquals(expectedCategoryUi, actualCategoryUi)
    }

    @Disabled
    @Test
    fun `test exam history is returned for selected category`() = runTest {
        val category = ExamCategory.PER
        val expectedCategoryUi = ExamCategoryUi(
            category = category,
            selected = true
        )

        val elementHistory = ExamHistory(
            id = "1",
            category = category,
            correctAnswers = 10,
            totalQuestions = 10,
            date = System.currentTimeMillis()
        )
        val elementHistoryUi = elementHistory.toExamHistoryUI().copy(onClick = {})
        val expectedHistoryList = listOf(elementHistory)

        coEvery { appSettings.getSelectedCategory() } returns category
        coEvery { examRepo.getExamsHistory(any()) } returns expectedHistoryList

        viewmodel.loadExamsHistory()
        advanceUntilIdle()

        val actualCategoryUi = viewmodel.getCategoryUi()
        val actualHistory = viewmodel.getExamsHistory(onOpenResultClick = { str: String -> })

        Assertions.assertEquals(expectedCategoryUi, actualCategoryUi)
        Assertions.assertEquals(expectedHistoryList.size, actualHistory.size)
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