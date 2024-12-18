package com.sergius.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ExamWithQuestionsDao {

    @Transaction
    @Query("SELECT DISTINCT q.subject FROM ExamEntity e " +
            "INNER JOIN QuestionEntity q ON e.id = q.examId " +
            "WHERE e.category = :category")
    fun getExamWithQuestions(category: String): Flow<List<String>>
}