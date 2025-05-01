package com.sergius.core.data

import com.google.common.truth.Truth
import com.sergius.common.android_test.KoinTestRule
import com.sergius.common.android_test.truth.ExamCategorySubject
import com.sergius.core.data.di.coreDataModule
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.exam.ExamCategory
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.koin.test.KoinTest
import org.koin.test.get

class SettingsAIT: KoinTest {
    @get:Rule
    val koinTestRule = KoinTestRule(
        listOf(coreDataModule)
    )

    private lateinit var appSettings: AppSettings

    @Before
    fun setup() {
        appSettings = get<AppSettings>()
    }

    @Test
    fun testCategorySelected() = runTest {
        ExamCategory.entries
            .minus(ExamCategory.UNDEFINED)
            .forEach {
                appSettings.saveSelectedCategory(it)
                val selectedCategory = appSettings.getSelectedCategory()
                ExamCategorySubject.assertThat(selectedCategory)
                    .isEqualTo(it)
            }
    }

    @Test
    fun testCurrentUserId() = runTest {
        val userId = "12345"
        appSettings.saveCurrentUserId(userId)

        val actualUserId = appSettings.getCurrentUserId()
        Truth.assertThat(actualUserId).isEqualTo(userId)

        appSettings.clearCurrentUserId()
        val actualUserIdAfterClear = appSettings.getCurrentUserId()
        Truth.assertThat(actualUserIdAfterClear).isEmpty()
    }
}