package com.sergius.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.sergius.core.database.entities.QuestionEntity
import com.sergius.core.database.entities.QuestionAndAnswerEntity
import com.sergius.core.database.entities.QuestionCountBySubjectEntity
import com.sergius.core.domain.exam.ExamCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {

    @Upsert
    suspend fun upsertQuestion(question: QuestionEntity)

    @Query("SELECT * FROM QuestionEntity WHERE id = :id")
    suspend fun getQuestion(id: String): QuestionEntity

    @Query("SELECT * FROM QuestionEntity")
    fun getQuestion(): Flow<List<QuestionEntity>>

    @Query("DELETE FROM QuestionEntity WHERE id = :id")
    suspend fun deleteQuestion(id: String)

    @Query("DELETE FROM QuestionEntity")
    suspend fun deleteAllQuestions()

    @Transaction
    @Query("SELECT DISTINCT q.id, a.id as answerId, a.answeredAt, " +
            "a.selectedOption, " +
            "o.option AS correctOption, q.question, q.subject " +
            "FROM questionentity q JOIN answerentity a ON q.id = a.questionId " +
            "JOIN questionoptionentity o ON q.id = o.questionId " +
            "WHERE o.isCorrect = 1 " +
            "AND a.answeredAt = (SELECT max(a.answeredAt) AS latestAnswer FROM answerentity a WHERE a.questionId = q.id) " +
            "ORDER BY q.subject, q.id")
    fun getQuestionsWithAnswers(): List<QuestionAndAnswerEntity>

    @Query("Select q.subject, count(q.question) AS count " +
            "FROM QuestionEntity q " +
            "where q.subject in (SELECT DISTINCT q.subject " +
            "FROM ExamEntity e " +
            "INNER JOIN QuestionEntity q ON e.id = q.examId " +
            "WHERE e.category = :category) " +
            "Group By q.subject")
    fun getQuestionsCountBySubject(category: ExamCategory): List<QuestionCountBySubjectEntity>

//    @Transaction
//    @Query("SELECT DISTINCT q.id, a.id, a.selectedOption, " +
//            "o.option AS correctOption, q.question, q.subject " +
//            "FROM questionentity q JOIN answerentity a ON q.id = a.questionId " +
//            "JOIN questionoptionentity o ON q.id = o.questionId " +
//            "WHERE o.isCorrect = 1 " +
//            "AND q.id IN (:questionIds) " +
//            "AND a.id IN (:answersIds) " +
//            "ORDER BY q.subject, q.id")
//    fun getQuestionsWithAnswers(questionIds: List<String>, answersIds: List<String>): List<QuestionAndAnswerEntity>
}