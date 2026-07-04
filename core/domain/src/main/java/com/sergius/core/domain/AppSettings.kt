package com.sergius.core.domain

import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.core.domain.exam.ExamSubject
import kotlinx.coroutines.flow.Flow
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

interface AppSettings {
    suspend fun getSelectedCategory(): ExamCategory
    fun getSelectedCategoryAsFlow(): Flow<ExamCategory>
    suspend fun saveSelectedCategory(examCategory: ExamCategory)

    suspend fun getCurrentUserId(): String
    fun getCurrentUserIdAsFlow(): Flow<String>

    suspend fun saveCurrentUserId(userId: String)
    suspend fun clearCurrentUserId()
    suspend fun saveAdCooldownPeriod(adCooldownPeriod: Long)
    suspend fun getAdCooldownPeriod(): Long

    @OptIn(ExperimentalTime::class)
    suspend fun getLastAdShownTime(): Instant
    suspend fun saveLastAdShownTime()

    suspend fun saveAppMinEngagementScore(appMinEngagementScore: Int)
    suspend fun getAppMinEngagementScore(): Int

    suspend fun resetAppEngagementScore()
    suspend fun getAppEngagementScore(): Int
    suspend fun incrementAppEngagementScore()

    suspend fun resetAdOpportunityCount()
    suspend fun getAdOpportunityCount(): Int
    suspend fun incrementAdOpportunityCount()

    suspend fun saveAdOpportunityThreshold(adOpportunityThreshold: Int)
    suspend fun getAdOpportunityThreshold(): Int

    suspend fun setSelectedSubject(subject: ExamSubject)
    suspend fun getSelectedSubject(): ExamSubject

    suspend fun setSelectedSubMode(mode: ExamSubMode)
    suspend fun getSelectedSubMode(): ExamSubMode
    fun getSelectedSubModeAsFlow(): Flow<ExamSubMode>

    suspend fun setSelectedExamResultId(examId: String)
    suspend fun getSelectedExamResultId(): String

    suspend fun setQuestionsAmountRemote(count: Int)
    suspend fun getQuestionsAmountRemote(): Int?

    suspend fun isPremiumUser(): Boolean
    fun isPremiumUserAsFlow(): Flow<Boolean>
    suspend fun setPremiumUser(isPremium: Boolean)

    suspend fun getPremiumPurchaseDate(): Long?
    suspend fun setPremiumPurchaseDate(purchaseDate: Long?)

    suspend fun getSubscriptionEndDate(): Long?
    suspend fun setSubscriptionEndDate(endDate: Long?)

    suspend fun setIsFreemium(isFreemium: Boolean)
    suspend fun getIsFreemium(): Boolean
}