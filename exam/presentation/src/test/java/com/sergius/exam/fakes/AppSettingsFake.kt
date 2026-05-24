package com.sergius.exam.fakes

import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.core.domain.exam.ExamSubject
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
class AppSettingsFake: AppSettings {

    private var selectedCategory: ExamCategory = ExamCategory.UNDEFINED
    private var currentUserId: String? = null
    private var adCooldownPeriod: Long = 0
    private var lastAdShownTime: Long = 0
    private var examResultId: String = ""
    private var selectedSubject: ExamSubject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE
    private var selectedSubMode: ExamSubMode = ExamSubMode.ALL_QUESTIONS
    private var engagementScore: Int = 0
    private var adOpportunity: Int = 0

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
        engagementScore = 0
    }

    override suspend fun getAppEngagementScore(): Int {
        return engagementScore
    }

    override suspend fun incrementAppEngagementScore() {
        engagementScore++
    }

    override suspend fun resetAdOpportunityCount() {
        adOpportunity = 0
    }

    override suspend fun getAdOpportunityCount(): Int {
        return adOpportunity
    }

    override suspend fun incrementAdOpportunityCount() {
        adOpportunity++
    }

    override suspend fun saveAdOpportunityThreshold(adOpportunityThreshold: Int) {
        TODO("Not yet implemented")
    }

    override suspend fun getAdOpportunityThreshold(): Int {
        TODO("Not yet implemented")
    }

    override suspend fun setSelectedSubject(subject: ExamSubject) {
        selectedSubject = subject
    }

    override suspend fun getSelectedSubject(): ExamSubject {
        return selectedSubject
    }

    override suspend fun setSelectedSubMode(mode: ExamSubMode) {
        selectedSubMode = mode
    }

    override suspend fun getSelectedSubMode(): ExamSubMode {
        return selectedSubMode
    }

    override suspend fun setSelectedExamResultId(examId: String) {
        examResultId = examId
    }

    override suspend fun getSelectedExamResultId(): String {
        return examResultId
    }

    override suspend fun setQuestionsAmountRemote(count: Int) {
        TODO("Not yet implemented")
    }

    override suspend fun getQuestionsAmountRemote(): Int? {
        return 2 //ExamRepositoryFake.testListOfQuestion.size
    }

    override suspend fun isPremiumUser(): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun setPremiumUser(isPremium: Boolean) {
        TODO("Not yet implemented")
    }

    override suspend fun getPremiumPurchaseDate(): Long? {
        TODO("Not yet implemented")
    }

    override suspend fun setPremiumPurchaseDate(purchaseDate: Long?) {
        TODO("Not yet implemented")
    }

    override suspend fun getSubscriptionEndDate(): Long? {
        TODO("Not yet implemented")
    }

    override suspend fun setSubscriptionEndDate(endDate: Long?) {
        TODO("Not yet implemented")
    }

    override suspend fun setIsFreemium(isFreemium: Boolean) {
        TODO("Not yet implemented")
    }

    override suspend fun getIsFreemium(): Boolean {
        TODO("Not yet implemented")
    }
}