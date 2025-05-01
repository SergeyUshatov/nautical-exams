package com.sergius.core.domain

import com.sergius.core.domain.exam.ExamCategory

interface AppSettings {
    suspend fun getSelectedCategory(): ExamCategory
    suspend fun saveSelectedCategory(examCategory: ExamCategory)
    suspend fun getCurrentUserId(): String
    suspend fun saveCurrentUserId(userId: String)
    suspend fun clearCurrentUserId()
}