package com.sergius.exam.presentation.settings

import app.cash.turbine.test
import com.sergius.admob.data.IInterstitialAdManager
import com.sergius.auth.domain.AuthRepository
import com.sergius.common.test.MainCoroutineExtension
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.exam.fakes.AdMobManagerFake
import com.sergius.exam.fakes.AppSettingsFake
import com.sergius.exam.fakes.ExamRepositoryFake
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(MainCoroutineExtension::class)
class SettingsViewModelTest {
    private val examRepo: ExamRepository = ExamRepositoryFake()
    private val authRepository: AuthRepository = mockk(relaxed = true)
    private val appSettings: AppSettings = AppSettingsFake()
    private val adMobManager: IInterstitialAdManager = AdMobManagerFake()
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
    private val coroutineScope = CloseableCoroutineScope(SupervisorJob() + testDispatcher)
    private lateinit var viewmodel: SettingsViewModel

    @BeforeEach
    fun setup() {
        runBlocking {
            appSettings.saveSelectedCategory(ExamCategory.PER)
        }
        viewmodel = SettingsViewModel(
            authRepository = authRepository,
            examRepository = examRepo,
            appSettings = appSettings,
            adMobManager = adMobManager,
            coroutineScope = coroutineScope,
            dispatcher = testDispatcher
        )
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `test get selected category`() = runTest(testDispatcher) {
        viewmodel.state.test {
            val state1 = awaitItem()
            assertTrue(state1.isLoading)

            val state2 = awaitItem()
            assertFalse(state2.isLoading)
            assertEquals(ExamCategory.PER, state2.selectedCategory)
        }
    }

    @Test
    fun `test select category`() = runTest(testDispatcher) {
        viewmodel.state.test {
            val state1 = awaitItem()
            assertTrue(state1.isLoading)

            val state2 = awaitItem()
            assertFalse(state2.isLoading)

            viewmodel.selectCategory("PNB")
            advanceUntilIdle()

            val state3 = awaitItem()
            assert(state3.selectedCategory == ExamCategory.PNB)
        }
    }
}