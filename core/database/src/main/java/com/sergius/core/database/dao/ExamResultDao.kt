package com.sergius.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.sergius.core.database.entities.ExamResultEntity
import com.sergius.core.database.entities.ExamResultWithAnswersEntity
import com.sergius.core.database.views.ExamResultHistoryView
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamResultType

@Dao
interface ExamResultDao {
    @Upsert
    suspend fun upsertExamResult(examResult: ExamResultEntity)

    @Transaction
    @Query("SELECT * FROM examresulthistoryview " +
            "WHERE category = :category " +
            "AND type = :type " +
            "LIMIT 5")
    fun getExamResults(category: ExamCategory, type: ExamResultType = ExamResultType.Simulation): List<ExamResultHistoryView>

    @Query("DELETE FROM exam_result")
    fun deleteExams()
}