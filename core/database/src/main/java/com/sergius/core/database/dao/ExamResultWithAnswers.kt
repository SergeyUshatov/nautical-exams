package com.sergius.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.sergius.core.database.entities.ExamResultWithAnswersEntity
import com.sergius.core.domain.exam.ExamResultId

@Dao
fun interface ExamResultWithAnswers {

    @Transaction
    @Query("SELECT * FROM exam_result WHERE id = :resultId")
    fun getExamResultWithAnswers(resultId: ExamResultId): ExamResultWithAnswersEntity
}