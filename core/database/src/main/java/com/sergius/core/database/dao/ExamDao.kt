package com.sergius.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.sergius.core.database.entities.ExamEntity
import com.sergius.core.domain.exam.ExamCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface ExamDao {

    @Upsert
    suspend fun upsertExam(exam: ExamEntity)

    @Upsert
    suspend fun upsertExams(exam: List<ExamEntity>)

    @Query("SELECT * FROM ExamEntity WHERE id = :id")
    fun getExam(id: String): ExamEntity

    @Query("SELECT * FROM ExamEntity ORDER BY year DESC, month DESC")
    fun getExams(): Flow<List<ExamEntity>>

    @Query("DELETE FROM ExamEntity WHERE id = :id")
    suspend fun deleteExam(id: String)

    @Query("DELETE FROM ExamEntity")
    suspend fun deleteAllExams()

    @Transaction
    @Query("SELECT DISTINCT category FROM ExamEntity")
    fun getExamsCategories(): Flow<List<ExamCategory>>
}