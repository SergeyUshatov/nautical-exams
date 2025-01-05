package com.sergius.core.database.dao

import androidx.room.Dao
import androidx.room.Upsert
import com.sergius.core.database.entities.ExamResultEntity

@Dao
interface ExamResultDao {
    @Upsert
    suspend fun upsertExamResult(examResult: ExamResultEntity)
}