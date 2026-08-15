package com.sergius.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.sergius.core.database.entities.QuestionAndAnswerEntity
import com.sergius.core.database.entities.QuestionCountBySubjectEntity
import com.sergius.core.database.entities.QuestionEntity
import com.sergius.core.domain.exam.ExamCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {

    @Upsert
    suspend fun upsertQuestion(question: QuestionEntity)

    @Transaction
    @Query("SELECT DISTINCT q.id, a.id as answerId, a.answeredAt, " +
            "a.selectedOption, " +
            "o.option AS correctOption, q.question, q.subject " +
            "FROM questionentity q JOIN answerentity a ON q.id = a.questionId " +
            "JOIN questionoptionentity o ON q.id = o.questionId " +
            "WHERE o.isCorrect = 1 " +
            "AND a.answeredAt = (SELECT max(a.answeredAt) AS latestAnswer FROM answerentity a WHERE a.questionId = q.id) " +
            "AND a.userId = :userId " +
            "ORDER BY q.subject, q.id")
    fun getQuestionsWithAnswers(userId: String): List<QuestionAndAnswerEntity>

    @Transaction
    @Query("SELECT DISTINCT q.id, a.id as answerId, a.answeredAt, " +
            "a.selectedOption, " +
            "o.option AS correctOption, q.question, q.subject " +
            "FROM questionentity q JOIN answerentity a ON q.id = a.questionId " +
            "JOIN questionoptionentity o ON q.id = o.questionId " +
            "WHERE o.isCorrect = 1 " +
            "AND a.answeredAt = (SELECT max(a.answeredAt) AS latestAnswer FROM answerentity a WHERE a.questionId = q.id) " +
            "AND a.userId = :userId " +
            "ORDER BY q.subject, q.id")
    fun getQuestionsWithAnswersAsFlow(userId: String): Flow<List<QuestionAndAnswerEntity>>

    @Query("Select q.subject, count(q.question) AS count " +
            "FROM QuestionEntity q " +
            "where q.subject in (SELECT DISTINCT q.subject " +
            "FROM ExamEntity e " +
            "INNER JOIN QuestionEntity q ON e.id = q.examId " +
            "WHERE e.category = :category) " +
            "Group By q.subject")
    fun getQuestionsCountBySubject(category: ExamCategory): List<QuestionCountBySubjectEntity>

    @Query("Select q.subject, count(q.question) AS count " +
            "FROM QuestionEntity q " +
            "where q.subject in (SELECT DISTINCT q.subject " +
            "FROM ExamEntity e " +
            "INNER JOIN QuestionEntity q ON e.id = q.examId " +
            "WHERE e.category = :category) " +
            "Group By q.subject")
    fun getQuestionsCountBySubjectAsFlow(category: ExamCategory): Flow<List<QuestionCountBySubjectEntity>>

    @Query("Select count(*) AS count FROM QuestionEntity")
    fun count(): Int

    @Query("Select count(*) AS count FROM QuestionEntity")
    fun countAsFlow(): Flow<Int>
}