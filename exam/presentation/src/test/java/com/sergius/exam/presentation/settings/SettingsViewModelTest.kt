package com.sergius.exam.presentation.settings

import com.sergius.admob.data.IInterstitialAdManager
import com.sergius.auth.domain.AuthRepository
import com.sergius.common.test.MainCoroutineExtension
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.exam.fakes.AdMobManagerFake
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(MainCoroutineExtension::class)
class SettingsViewModelTest {
    private var examRepo: ExamRepository = mockk(relaxed = true)
    private var authRepository: AuthRepository = mockk(relaxed = true)
    private var appSettings: AppSettings = mockk()
    private val adMobManager: IInterstitialAdManager = AdMobManagerFake()
    private lateinit var viewmodel: SettingsViewModel

    @BeforeEach
    fun setup() {
        viewmodel = SettingsViewModel(
            authRepository = authRepository,
            examRepository = examRepo,
            appSettings = appSettings,
            adMobManager = adMobManager
        )
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `test get selected category`() = runTest {
        coEvery { appSettings.getSelectedCategory() } returns ExamCategory.PER

        viewmodel.getSelectedCategory()
        advanceUntilIdle()

        assert(viewmodel.selectedCategory.value == ExamCategory.PER)
    }

    @Test
    fun `test select category`() = runTest {
        coEvery { appSettings.saveSelectedCategory(any()) } returns Unit
        coEvery { appSettings.getSelectedCategory() } returns ExamCategory.PER

        viewmodel.selectCategory("PER")
        advanceUntilIdle()

        viewmodel.getSelectedCategory()
        advanceUntilIdle()

        assert(viewmodel.selectedCategory.value == ExamCategory.PER)
    }
}