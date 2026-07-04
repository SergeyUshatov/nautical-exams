package com.sergius.core.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sergius.core.data.BuildConfig
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.core.domain.exam.ExamSubject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import timber.log.Timber
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class DataStoreSettings(
    private val dataStore: DataStore<Preferences>,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : AppSettings {

    override suspend fun getSelectedCategory(): ExamCategory {
        return withContext(dispatcher) {
            val examCategoryStr = dataStore.data
                .map { preferences ->
                    preferences[ACTIVE_EXAM_CATEGORY] ?: "PNB"
                }.first()

            val examCategory = ExamCategory.valueOf(examCategoryStr)
            Timber.i("Loaded exam category: $examCategory")
            examCategory
        }
    }

    override fun getSelectedCategoryAsFlow(): Flow<ExamCategory> {
        return dataStore.data
            .map { preferences ->
                val examCategoryStr = preferences[ACTIVE_EXAM_CATEGORY] ?: "PNB"
                ExamCategory.valueOf(examCategoryStr)
            }
            .distinctUntilChanged()
    }

    override suspend fun saveSelectedCategory(examCategory: ExamCategory) {
        dataStore.edit { preferences ->
            preferences[ACTIVE_EXAM_CATEGORY] = examCategory.name
        }
        Timber.i("Saved exam category: ${examCategory.name}")
    }

    override suspend fun getCurrentUserId(): String {
        return withContext(dispatcher) {
            val currentUserId = dataStore.data
                .map { preferences ->
                    preferences[ACTIVE_USER] ?: ""
                }.first()
            Timber.i("Loaded current user ID: $currentUserId")
            currentUserId
        }
    }

    override fun getCurrentUserIdAsFlow(): Flow<String> {
        return dataStore.data
            .map { preferences ->
                preferences[ACTIVE_USER] ?: ""
            }
            .distinctUntilChanged()
    }

    override suspend fun saveCurrentUserId(userId: String) {
        dataStore.edit { preferences ->
            preferences[ACTIVE_USER] = userId
        }
        Timber.i("Saved current user ID: $userId")
    }

    override suspend fun clearCurrentUserId() {
        withContext(dispatcher) {
            dataStore.edit { preferences ->
                preferences.remove(ACTIVE_USER)
            }
            Timber.i("Cleared current user ID")
        }
    }

    override suspend fun saveAdCooldownPeriod(adCooldownPeriod: Long) {
        dataStore.edit { preferences ->
            preferences[AD_COOLDOWN_PERIOD] = adCooldownPeriod
        }
        Timber.i("Saved ad cooldown period: $adCooldownPeriod")
    }

    override suspend fun getAdCooldownPeriod(): Long {
        return withContext(dispatcher) {
            val adCooldownPeriod = dataStore.data
                .map { preferences ->
                    preferences[AD_COOLDOWN_PERIOD] ?: BuildConfig.AD_COOLDOWN_PERIOD
                }.first()
            Timber.i("Loaded ad cooldown period: $adCooldownPeriod")
            adCooldownPeriod
        }
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun saveLastAdShownTime() {
        val now = Clock.System.now().toEpochMilliseconds()
        dataStore.edit { preferences ->
            preferences[AD_LAST_SHOWN_TIMESTAMP] = now
        }
        Timber.i("Saved last ad show time: $now")
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun getLastAdShownTime(): Instant {
        return withContext(dispatcher) {
            val lastAdShownTime = dataStore.data
                .map { preferences ->
                    (preferences[AD_LAST_SHOWN_TIMESTAMP] ?: 0L)
                        .let { Instant.fromEpochMilliseconds(it) }
                }.first()
            Timber.i("Loaded last ad show time: $lastAdShownTime")
            lastAdShownTime
        }
    }

    override suspend fun saveAppMinEngagementScore(appMinEngagementScore: Int) {
        dataStore.edit { preferences ->
            preferences[APP_MIN_ENGAGEMENT_SCORE] = appMinEngagementScore
        }
        Timber.i("Saved app min engagement score: $appMinEngagementScore")
    }

    override suspend fun getAppMinEngagementScore(): Int {
        return withContext(dispatcher) {
            val appMinEngagementScore = dataStore.data
                .map { preferences ->
                    preferences[APP_MIN_ENGAGEMENT_SCORE] ?: 0
                }.first()
            Timber.i("Loaded app min engagement score: $appMinEngagementScore")
            appMinEngagementScore
        }
    }

    override suspend fun resetAppEngagementScore() {
        if (getAppEngagementScore() > getAppMinEngagementScore()) {
            dataStore.edit { preferences ->
                preferences[APP_ENGAGEMENT_SCORE] = 0
            }
            Timber.i("Reset app engagement score to 0")
        }
    }

    override suspend fun getAppEngagementScore(): Int {
        return withContext(dispatcher) {
            val appEngagementScore = dataStore.data
                .map { preferences ->
                    preferences[APP_ENGAGEMENT_SCORE] ?: 0
                }.first()
            Timber.i("Loaded app engagement score: $appEngagementScore")
            appEngagementScore
        }
    }

    override suspend fun incrementAppEngagementScore() {
        val engagementScore = getAppEngagementScore() + 1
        dataStore.edit { preferences ->
            preferences[APP_ENGAGEMENT_SCORE] = engagementScore
        }
        Timber.i("Incremented app engagement score: $engagementScore")
    }

    override suspend fun resetAdOpportunityCount() {
        if (getAdOpportunityCount() >= getAdOpportunityThreshold()) {
            dataStore.edit { preferences ->
                preferences[AD_OPPORTUNITY_COUNT] = 0
            }
            Timber.i("Reset ad opportunity count to 0")
        }
    }

    override suspend fun getAdOpportunityCount(): Int {
        return withContext(dispatcher) {
            val adOpportunityCount = dataStore.data
                .map { preferences ->
                    preferences[AD_OPPORTUNITY_COUNT] ?: 0
                }.first()
            Timber.i("Loaded ad opportunity count: $adOpportunityCount")
            adOpportunityCount
        }
    }

    override suspend fun incrementAdOpportunityCount() {
        val appEngagementScore = getAppEngagementScore() + 1
        dataStore.edit { preferences ->
            preferences[AD_OPPORTUNITY_COUNT] = appEngagementScore
        }
        Timber.i("Incremented ad opportunity count: $appEngagementScore")
    }

    override suspend fun saveAdOpportunityThreshold(adOpportunityThreshold: Int) {
        dataStore.edit { preferences ->
            preferences[AD_OPPORTUNITY_THRESHOLD] = adOpportunityThreshold
        }
        Timber.i("Saved ad opportunity threshold: $adOpportunityThreshold")
    }

    override suspend fun getAdOpportunityThreshold(): Int {
        return withContext(dispatcher) {
            val adOpportunityThreshold = dataStore.data
                .map { preferences ->
                    preferences[AD_OPPORTUNITY_THRESHOLD] ?: 0
                }.first()
            Timber.i("Loaded ad opportunity threshold: $adOpportunityThreshold")
            adOpportunityThreshold
        }
    }

    override suspend fun setSelectedSubject(subject: ExamSubject) {
        dataStore.edit { preferences ->
            preferences[SELECTED_SUBJECT] = subject.name
        }
        Timber.i("Saved selected subject: $subject")
    }

    override suspend fun getSelectedSubject(): ExamSubject {
        return withContext(dispatcher) {
            val subject = dataStore.data
                .map { preferences ->
                    preferences[SELECTED_SUBJECT] ?: ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE.name
                }.first()
            Timber.i("Retrieved subject: $subject")
            ExamSubject.valueOf(subject)
        }
    }

    override suspend fun setSelectedSubMode(mode: ExamSubMode) {
        dataStore.edit { preferences ->
            preferences[SELECTED_SUB_MODE] = mode.name
        }
        Timber.i("Saved selected mode: $mode")
    }

    override suspend fun getSelectedSubMode(): ExamSubMode {
        return withContext(dispatcher) {
            val mode = dataStore.data
                .map { preferences ->
                    preferences[SELECTED_SUB_MODE] ?: ExamSubMode.ALL_QUESTIONS.name
                }.first()
            Timber.i("Retrieved sub mode: $mode")
            ExamSubMode.valueOf(mode)
        }
    }

    override fun getSelectedSubModeAsFlow(): Flow<ExamSubMode> {
        return dataStore.data
            .map { preferences ->
                val mode = preferences[SELECTED_SUB_MODE] ?: ExamSubMode.ALL_QUESTIONS.name
                ExamSubMode.valueOf(mode)
            }
            .distinctUntilChanged()
    }

    override suspend fun setSelectedExamResultId(examId: String) {
        dataStore.edit { preferences ->
            preferences[SELECTED_EXAM_ID] = examId
        }
        Timber.i("Saved selected exam id: $examId")
    }

    override suspend fun getSelectedExamResultId(): String {
        return withContext(dispatcher) {
            val id = dataStore.data
                .map { preferences ->
                    preferences[SELECTED_EXAM_ID] ?: ""
                }.first()
            Timber.i("Retrieved exam id: $id")
            id
        }
    }

    override suspend fun setQuestionsAmountRemote(count: Int) {
        dataStore.edit { preferences ->
            preferences[QUESTIONS_AMOUNT_REMOTE] = count
        }
        Timber.i("Set amount of questions remote: $count")
    }

    override suspend fun getQuestionsAmountRemote(): Int? {
        return withContext(dispatcher) {
            val countToSync = dataStore.data
                .map { preferences ->
                    preferences[QUESTIONS_AMOUNT_REMOTE]
                }.first()
            Timber.i("Loaded property amount of questions remote: $countToSync")
            countToSync
        }
    }

    override suspend fun isPremiumUser(): Boolean {
        return withContext(dispatcher) {
            val isPremiumUser = dataStore.data
                .map { preferences ->
                    preferences[IS_PREMIUM_USER] ?: false
                }.first()
            Timber.i("Retrieved is premium user: $isPremiumUser")
            isPremiumUser
        }
    }

    override fun isPremiumUserAsFlow(): Flow<Boolean> {
        return dataStore.data
            .map { preferences ->
                preferences[IS_PREMIUM_USER] ?: false
            }
            .distinctUntilChanged()
    }

    override suspend fun setPremiumUser(isPremium: Boolean) {
        dataStore.edit { preferences ->
            preferences[IS_PREMIUM_USER] = isPremium
        }
        Timber.i("Set premium user: $isPremium")
    }

    override suspend fun getPremiumPurchaseDate(): Long? {
        return withContext(dispatcher) {
            val purchaseDate = dataStore.data
                .map { preferences ->
                    preferences[PURCHASE_DATE_TIME]
                }.first()
            Timber.i("Retrieved purchase date: $purchaseDate")
            purchaseDate
        }
    }

    override suspend fun setPremiumPurchaseDate(purchaseDate: Long?) {
        dataStore.edit { preferences ->
            if (purchaseDate == null) {
                preferences.remove(PURCHASE_DATE_TIME)
            } else {
                preferences[PURCHASE_DATE_TIME] = purchaseDate
            }
        }
        Timber.i("Set purchase date: $purchaseDate")
    }

    override suspend fun getSubscriptionEndDate(): Long? {
        return withContext(dispatcher) {
            val subscriptionEndDate = dataStore.data
                .map { preferences ->
                    preferences[SUBSCRIPTION_END_DATE_TIME]
                }.first()
            Timber.i("Retrieved subscription end date: $subscriptionEndDate")
            subscriptionEndDate
        }
    }

    override suspend fun setSubscriptionEndDate(endDate: Long?) {
        dataStore.edit { preferences ->
            if (endDate == null) {
                preferences.remove(SUBSCRIPTION_END_DATE_TIME)
            } else {
                preferences[SUBSCRIPTION_END_DATE_TIME] = endDate
            }
        }
        Timber.i("Set subscription end date: $endDate")
    }

    override suspend fun setIsFreemium(isFreemium: Boolean) {
        dataStore.edit { preferences ->
            preferences[IS_FREEMIUM_USER] = isFreemium
        }
        Timber.i("Set freemium user: $isFreemium")
    }

    override suspend fun getIsFreemium(): Boolean {
        return withContext(dispatcher) {
            val isFreemiumUser = dataStore.data
                .map { preferences ->
                    preferences[IS_FREEMIUM_USER] ?: false
                }.first()
            Timber.i("Retrieved is freemium user: $isFreemiumUser")
            isFreemiumUser
        }
    }

    companion object {
        private val QUESTIONS_AMOUNT_REMOTE = intPreferencesKey("questions_amount_remote")
        private val ACTIVE_EXAM_CATEGORY = stringPreferencesKey("active_exam_category")
        private val ACTIVE_USER = stringPreferencesKey("active_user")
        private val SELECTED_SUBJECT = stringPreferencesKey("selected_subject")
        private val SELECTED_SUB_MODE = stringPreferencesKey("selected_sub_mode")
        private val SELECTED_EXAM_ID = stringPreferencesKey("selected_exam_id")
        private val APP_ENGAGEMENT_SCORE = intPreferencesKey("app_engagement_score")
        private val APP_MIN_ENGAGEMENT_SCORE = intPreferencesKey("app_min_engagement_score")
        private val AD_COOLDOWN_PERIOD = longPreferencesKey("ad_cooldown_period")
        private val AD_LAST_SHOWN_TIMESTAMP = longPreferencesKey("ad_last_shown_timestamp")
        private val AD_OPPORTUNITY_COUNT = intPreferencesKey("ad_opportunity_count")
        private val AD_OPPORTUNITY_THRESHOLD = intPreferencesKey("ad_opportunity_threshold")
        private val IS_PREMIUM_USER = booleanPreferencesKey("is_premium_user")
        private val IS_FREEMIUM_USER = booleanPreferencesKey("is_freemium_user")
        private val PURCHASE_DATE_TIME = longPreferencesKey("purchase_date_time")
        private val SUBSCRIPTION_END_DATE_TIME = longPreferencesKey("subscription_end_date_time")
    }
}