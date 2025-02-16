package com.sergius.core.domain

import com.sergius.core.domain.exam.ExamCategory

interface AppSettings {
    suspend fun get(): ExamCategory
    suspend fun set(examCategory: ExamCategory)
}