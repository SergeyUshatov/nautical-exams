package com.sergius.auth.presentation

import android.content.Context
import com.sergius.auth.domain.AuthRepository
import com.sergius.common.test.MainCoroutineExtension
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamRepository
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
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(MainCoroutineExtension::class)
class SignInViewModelTest {
    private var authRepository: AuthRepository = mockk()
    private var appSettings: AppSettings = mockk()
    private var examRepo: ExamRepository = mockk()
    private var context: Context = mockk()

    private lateinit var viewmodel: SignInViewModel

    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
    private val coroutineScope = CloseableCoroutineScope(SupervisorJob() + testDispatcher)


    @BeforeEach
    fun setup() {
        coEvery { authRepository.getCurrentUserId() } returns "1"
        coEvery { authRepository.isLoggedIn() } returns true
        viewmodel = SignInViewModel(
            authRepository = authRepository,
            appSettings = appSettings,
            examRepo = examRepo,
            dispatcher = testDispatcher,
            coroutineScope = coroutineScope
        )
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `test user already is logged in`() = runTest(testDispatcher) {
//        assertFalse(viewmodel.loggedIn.value)

        viewmodel.signInWithGoogle("testClientId", context)
        advanceUntilIdle()

        assertTrue(viewmodel.loggedIn.value)
    }
}