package com.sergius.exam.fakes

import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.exam.ExamCategory
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
class AppSettingsFake: AppSettings {

    private var selectedCategory: ExamCategory = ExamCategory.UNDEFINED
    private var currentUserId: String? = null
    private var adCooldownPeriod: Long = 0
    private var lastAdShownTime: Long = 0

    override suspend fun getSelectedCategory(): ExamCategory {
        return selectedCategory
    }

    override suspend fun saveSelectedCategory(examCategory: ExamCategory) {
        selectedCategory = examCategory
    }

    override suspend fun getCurrentUserId(): String {
        return currentUserId ?: ""
    }

    override suspend fun saveCurrentUserId(userId: String) {
        currentUserId = userId
    }

    override suspend fun clearCurrentUserId() {
        currentUserId = null
    }

    override suspend fun saveAdCooldownPeriod(adCooldownPeriod: Long) {
        this.adCooldownPeriod = adCooldownPeriod
    }

    override suspend fun getAdCooldownPeriod(): Long {
        return adCooldownPeriod
    }

    override suspend fun saveLastAdShownTime() {
        lastAdShownTime = Clock.System.now().toEpochMilliseconds()
    }

    override suspend fun getLastAdShownTime(): Instant {
        return Instant.fromEpochMilliseconds(lastAdShownTime)
    }

    override suspend fun saveAppMinEngagementScore(appMinEngagementScore: Int) {
        TODO("Not yet implemented")
    }

    override suspend fun getAppMinEngagementScore(): Int {
        TODO("Not yet implemented")
    }

    override suspend fun resetAppEngagementScore() {
        TODO("Not yet implemented")
    }

    override suspend fun getAppEngagementScore(): Int {
        TODO("Not yet implemented")
    }

    override suspend fun incrementAppEngagementScore() {
        TODO("Not yet implemented")
    }

    override suspend fun resetAdOpportunityCount() {
        TODO("Not yet implemented")
    }

    override suspend fun getAdOpportunityCount(): Int {
        TODO("Not yet implemented")
    }

    override suspend fun incrementAdOpportunityCount() {
        TODO("Not yet implemented")
    }

    override suspend fun saveAdOpportunityThreshold(adOpportunityThreshold: Int) {
        TODO("Not yet implemented")
    }

    override suspend fun getAdOpportunityThreshold(): Int {
        TODO("Not yet implemented")
    }
}