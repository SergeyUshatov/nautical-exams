package com.sergius.exam.fakes

import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.exam.ExamCategory

class AppSettingsFake: AppSettings {

    private var selectedCategory: ExamCategory = ExamCategory.UNDEFINED
    private var currentUserId: String? = null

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
}