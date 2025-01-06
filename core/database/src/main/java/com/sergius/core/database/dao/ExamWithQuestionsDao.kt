package com.sergius.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamSubject

@Dao
interface ExamWithQuestionsDao {

    @Transaction
    @Query("SELECT DISTINCT q.subject FROM ExamEntity e " +
            "INNER JOIN QuestionEntity q ON e.id = q.examId " +
            "WHERE e.category = :category")
    fun getSubjectsByCategory(category: ExamCategory): List<ExamSubject>
}