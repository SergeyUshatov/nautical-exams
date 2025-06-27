package com.sergius.core.domain

import com.sergius.core.domain.exam.ExamCategory
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

interface AppSettings {
    suspend fun getSelectedCategory(): ExamCategory
    suspend fun saveSelectedCategory(examCategory: ExamCategory)
    suspend fun getCurrentUserId(): String
    suspend fun saveCurrentUserId(userId: String)
    suspend fun clearCurrentUserId()
    suspend fun saveAdCooldownPeriod(adCooldownPeriod: Long)
    suspend fun getAdCooldownPeriod(): Long

    suspend fun saveLastAdShownTime()

    @OptIn(ExperimentalTime::class)
    suspend fun getLastAdShownTime(): Instant
}