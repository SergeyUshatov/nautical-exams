package com.sergius.core.data

import com.sergius.common.android_test.KoinTestRule
import com.sergius.core.data.di.coreDataModule
import com.sergius.core.domain.exam.ExamRepository
import org.junit.Before
import org.junit.Rule
import org.koin.test.KoinTest
import org.koin.test.get

class OfflineExamRepoAIT: KoinTest {
    @get:Rule
    val koinTestRule = KoinTestRule(
        listOf(coreDataModule)
    )

    private lateinit var offlineRepo: ExamRepository

    @Before
    fun setup() {
        offlineRepo = get<ExamRepository>()
    }
}