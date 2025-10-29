package com.sergius.exam.presentation.exam_result

import app.cash.turbine.test
import com.sergius.admob.data.IInterstitialAdManager
import com.sergius.common.test.MainCoroutineExtension
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.exam.domain.ExamResultUi
import com.sergius.exam.domain.isValid
import com.sergius.exam.fakes.AdMobManagerFake
import com.sergius.exam.fakes.AppSettingsFake
import com.sergius.exam.fakes.ExamRepositoryFake
import com.sergius.exam.presentation.mappers.toExamResultUi
import com.sergius.exam.truth.extension.ExamResultUiSubject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(MainCoroutineExtension::class)
class ExamResultViewModelTest {

    private val appSettings: AppSettings = AppSettingsFake()
    private val adMobManager: IInterstitialAdManager = AdMobManagerFake()
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
    private val coroutineScope = CloseableCoroutineScope(SupervisorJob() + testDispatcher)

    private var examRepo: ExamRepository = ExamRepositoryFake()
    private lateinit var viewmodel: ExamResultViewModel

    @BeforeEach
    fun setup() {
        viewmodel = ExamResultViewModel(
            examRepository = examRepo,
            appSettings = appSettings,
            adMobManager = adMobManager,
            dispatcher = testDispatcher,
            coroutineScope = coroutineScope
        )
    }

    @Test
    fun `test updates exam result`() = runTest(testDispatcher) {
        val initialExamResultUi = ExamResultUi(category = ExamCategory.UNDEFINED)
        val expectedExamResult = examRepo.getExamResult("1").toExamResultUi()
        appSettings.setSelectedExamResultId("1")

        viewmodel.state.test {
            val item = awaitItem()
            Assertions.assertTrue(item.isLoading)
            Assertions.assertEquals(item.examResult, initialExamResultUi)

            val item2 = awaitItem()
            Assertions.assertFalse(item2.isLoading)
            ExamResultUiSubject.assertThat(item2.examResult)
                .isValid(expectedExamResult.isValid())
                .hasId(expectedExamResult.id!!)
                .hasCategory(expectedExamResult.category)
                .hasType(expectedExamResult.type!!)
                .hasUserId(expectedExamResult.userId!!)
                .hasCreatedAt(expectedExamResult.createdAt!!)
                .hasCorrectAnswers(expectedExamResult.correctAnswers)
                .hasIncorrectAnswers(expectedExamResult.incorrectAnswers)
                .hasTotalQuestions(expectedExamResult.totalQuestions)
                .hasStatus(expectedExamResult.status)
                .hasAnswers(expectedExamResult.answers)
        }
    }
}